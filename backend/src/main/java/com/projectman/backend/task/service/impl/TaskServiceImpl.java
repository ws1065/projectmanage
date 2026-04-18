package com.projectman.backend.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.projectman.backend.comment.entity.CommentLog;
import com.projectman.backend.comment.mapper.CommentLogMapper;
import com.projectman.backend.task.entity.Task;
import com.projectman.backend.task.enums.TaskStatus;
import com.projectman.backend.task.mapper.TaskMapper;
import com.projectman.backend.task.service.TaskService;
import com.projectman.backend.task.vo.UserDailyLoadVO;
import com.projectman.backend.user.entity.User;
import com.projectman.backend.user.mapper.UserMapper;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private static final BigDecimal STANDARD_DAILY_HOURS = BigDecimal.valueOf(8);
    private static final DateTimeFormatter DB_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String ENTITY_TYPE_TASK = "TASK";
    private static final String COMMENT_TYPE_SYSTEM = "SYSTEM";

    private final TaskMapper taskMapper;
    private final CommentLogMapper commentLogMapper;
    private final UserMapper userMapper;
    private final PermissionService permissionService;

    public TaskServiceImpl(TaskMapper taskMapper,
                           CommentLogMapper commentLogMapper,
                           UserMapper userMapper,
                           PermissionService permissionService) {
        this.taskMapper = taskMapper;
        this.commentLogMapper = commentLogMapper;
        this.userMapper = userMapper;
        this.permissionService = permissionService;
    }

    @Override
    public Task findTask(Long taskId) {
        return requireTask(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task startTask(Long taskId, Long operatorId) {
        Task task = requireTask(taskId);
        validateOperator(task, operatorId);
        validateStartable(task);

        LocalDateTime now = LocalDateTime.now();
        task.setStatus(TaskStatus.IN_PROGRESS.getCode());
        if (task.getActualStartTime() == null) {
            task.setActualStartTime(now);
        }
        task.setOverdueFlag(isOverdue(task, now));
        task.setUpdatedAt(now);

        taskMapper.updateById(task);
        appendLifecycleLog(task, operatorId, "START", "任务开始");
        if (Boolean.TRUE.equals(task.getOverdueFlag())) {
            appendLifecycleLog(task, operatorId, "OVERDUE", "任务开始时已逾期");
        }
        return taskMapper.selectById(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Task completeTask(Long taskId, Long operatorId, BigDecimal actualHours, String delayReason) {
        Task task = requireTask(taskId);
        validateOperator(task, operatorId);
        validateCompletable(task);

        LocalDateTime now = LocalDateTime.now();
        boolean overdue = isOverdue(task, now);
        if (overdue && isBlank(delayReason)) {
            throw new IllegalStateException("任务已逾期，完成前必须填写延期原因");
        }

        task.setStatus(TaskStatus.COMPLETED.getCode());
        task.setActualEndTime(now);
        task.setActualHours(resolveCompletedHours(task, actualHours));
        task.setOverdueFlag(overdue);
        task.setDelayReason(overdue ? delayReason.trim() : task.getDelayReason());
        task.setUpdatedAt(now);

        taskMapper.updateById(task);
        appendLifecycleLog(task, operatorId, overdue ? "COMPLETE_WITH_DELAY" : "COMPLETE",
            overdue ? "任务完成，延期原因：" + delayReason.trim() : "任务完成");
        return taskMapper.selectById(taskId);
    }

    @Override
    public List<UserDailyLoadVO> calculateDailyLoad(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("日期范围无效");
        }

        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>()
            .eq(User::getDeleted, 0)
            .eq(User::getEnabled, true)
            .orderByAsc(User::getId));

        List<LocalDate> calendar = buildCalendar(startDate, endDate);
        Map<Long, String> userDisplayNames = users.stream()
            .collect(Collectors.toMap(User::getId, User::getDisplayName, (left, right) -> left, LinkedHashMap::new));

        Map<Long, Map<LocalDate, LoadAccumulator>> matrix = initializeMatrix(users, calendar);
        List<Task> tasks = taskMapper.selectForLoadRange(
            startDate.atStartOfDay().format(DB_TIME_FORMATTER),
            endDate.atTime(LocalTime.MAX).format(DB_TIME_FORMATTER)
        );

        for (Task task : tasks) {
            if (task.getAssigneeUserId() == null) {
                continue;
            }

            LocalDate effectiveStart = resolveEffectiveStartDate(task);
            LocalDate effectiveEnd = resolveEffectiveEndDate(task);
            if (effectiveStart == null || effectiveEnd == null) {
                continue;
            }

            LocalDate overlapStart = effectiveStart.isAfter(startDate) ? effectiveStart : startDate;
            LocalDate overlapEnd = effectiveEnd.isBefore(endDate) ? effectiveEnd : endDate;
            if (overlapEnd.isBefore(overlapStart)) {
                continue;
            }

            List<LocalDate> distributedDays = workingDaysBetween(overlapStart, overlapEnd);
            if (distributedDays.isEmpty()) {
                continue;
            }

            BigDecimal totalHours = resolveLoadHours(task);
            if (totalHours.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal dailyHours = totalHours.divide(BigDecimal.valueOf(distributedDays.size()), 4, RoundingMode.HALF_UP);
            Map<LocalDate, LoadAccumulator> userLoads = matrix.computeIfAbsent(task.getAssigneeUserId(), key -> buildEmptyLoadMap(calendar));
            for (LocalDate day : distributedDays) {
                LoadAccumulator accumulator = userLoads.computeIfAbsent(day, ignored -> new LoadAccumulator());
                accumulator.hours = accumulator.hours.add(dailyHours);
                accumulator.taskIds.add(task.getId());
            }
        }

        List<UserDailyLoadVO> result = new ArrayList<>();
        for (Map.Entry<Long, Map<LocalDate, LoadAccumulator>> userEntry : matrix.entrySet()) {
            Long userId = userEntry.getKey();
            String displayName = userDisplayNames.getOrDefault(userId, "未知成员");
            for (Map.Entry<LocalDate, LoadAccumulator> loadEntry : userEntry.getValue().entrySet()) {
                BigDecimal allocatedHours = loadEntry.getValue().hours.setScale(2, RoundingMode.HALF_UP);
                BigDecimal loadPercent = allocatedHours
                    .divide(STANDARD_DAILY_HOURS, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);

                result.add(new UserDailyLoadVO()
                    .setUserId(userId)
                    .setDisplayName(displayName)
                    .setDate(loadEntry.getKey())
                    .setAllocatedHours(allocatedHours)
                    .setLoadPercent(loadPercent)
                    .setTaskIds(new ArrayList<>(loadEntry.getValue().taskIds)));
            }
        }

        return result.stream()
            .sorted(Comparator.comparing(UserDailyLoadVO::getDate).thenComparing(UserDailyLoadVO::getUserId))
            .toList();
    }

    private Task requireTask(Long taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("taskId 不能为空");
        }
        Task task = taskMapper.selectById(taskId);
        if (task == null || Objects.equals(task.getDeleted(), 1)) {
            throw new IllegalArgumentException("任务不存在或已删除");
        }
        return task;
    }

    private void validateOperator(Task task, Long operatorId) {
        if (operatorId == null) {
            throw new IllegalArgumentException("operatorId 不能为空");
        }
        if (Objects.equals(task.getAssigneeUserId(), operatorId)) {
            return;
        }
        if (!permissionService.getCurrentUser(operatorId).getPermissions().contains("MANAGE_TASKS")) {
            throw new IllegalStateException("当前仅支持任务责任人执行开始/完成操作");
        }
    }

    private void validateStartable(Task task) {
        if (isBlank(task.getStatus())) {
            throw new IllegalStateException("任务状态缺失");
        }
        if (Objects.equals(task.getStatus(), TaskStatus.COMPLETED.getCode())
            || Objects.equals(task.getStatus(), TaskStatus.CANCELLED.getCode())) {
            throw new IllegalStateException("当前任务状态不允许开始");
        }
        if (task.getPlannedStartTime() == null || task.getPlannedEndTime() == null) {
            throw new IllegalStateException("任务缺少计划开始/结束时间，不能开始");
        }
    }

    private void validateCompletable(Task task) {
        if (!Objects.equals(task.getStatus(), TaskStatus.IN_PROGRESS.getCode())) {
            throw new IllegalStateException("仅进行中的任务允许完成");
        }
        if (task.getActualStartTime() == null) {
            throw new IllegalStateException("任务尚未开始，不能直接完成");
        }
    }

    private boolean isOverdue(Task task, LocalDateTime referenceTime) {
        return task.getPlannedEndTime() != null && referenceTime.isAfter(task.getPlannedEndTime());
    }

    private BigDecimal resolveCompletedHours(Task task, BigDecimal actualHours) {
        if (actualHours != null && actualHours.compareTo(BigDecimal.ZERO) >= 0) {
            return actualHours.setScale(2, RoundingMode.HALF_UP);
        }
        if (task.getEstimatedHours() != null) {
            return task.getEstimatedHours().setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private void appendLifecycleLog(Task task, Long operatorId, String actionType, String content) {
        CommentLog log = new CommentLog()
            .setEntityType(ENTITY_TYPE_TASK)
            .setEntityId(task.getId())
            .setRequirementId(task.getRequirementId())
            .setTaskId(task.getId())
            .setActionType(actionType)
            .setCommentType(COMMENT_TYPE_SYSTEM)
            .setOperatorUserId(operatorId)
            .setContent(content)
            .setCreatedAt(LocalDateTime.now());
        commentLogMapper.insert(log);
    }

    private LocalDate resolveEffectiveStartDate(Task task) {
        if (task.getActualStartTime() != null) {
            return task.getActualStartTime().toLocalDate();
        }
        return task.getPlannedStartTime() == null ? null : task.getPlannedStartTime().toLocalDate();
    }

    private LocalDate resolveEffectiveEndDate(Task task) {
        if (task.getActualEndTime() != null) {
            return task.getActualEndTime().toLocalDate();
        }
        if (task.getPlannedEndTime() == null) {
            return null;
        }

        LocalDate plannedEndDate = task.getPlannedEndTime().toLocalDate();
        if (Objects.equals(task.getStatus(), TaskStatus.COMPLETED.getCode())) {
            return plannedEndDate;
        }

        LocalDate today = LocalDate.now();
        return plannedEndDate.isBefore(today) ? today : plannedEndDate;
    }

    private BigDecimal resolveLoadHours(Task task) {
        if (Objects.equals(task.getStatus(), TaskStatus.COMPLETED.getCode()) && task.getActualHours() != null) {
            return task.getActualHours();
        }
        return task.getEstimatedHours() == null ? BigDecimal.ZERO : task.getEstimatedHours();
    }

    private List<LocalDate> buildCalendar(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            dates.add(cursor);
            cursor = cursor.plusDays(1);
        }
        return dates;
    }

    private Map<Long, Map<LocalDate, LoadAccumulator>> initializeMatrix(List<User> users, List<LocalDate> calendar) {
        Map<Long, Map<LocalDate, LoadAccumulator>> matrix = new LinkedHashMap<>();
        for (User user : users) {
            matrix.put(user.getId(), buildEmptyLoadMap(calendar));
        }
        return matrix;
    }

    private Map<LocalDate, LoadAccumulator> buildEmptyLoadMap(List<LocalDate> calendar) {
        Map<LocalDate, LoadAccumulator> loadMap = new LinkedHashMap<>();
        for (LocalDate date : calendar) {
            loadMap.put(date, new LoadAccumulator());
        }
        return loadMap;
    }

    private List<LocalDate> workingDaysBetween(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> workingDays = new ArrayList<>();
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            if (!isWeekend(cursor)) {
                workingDays.add(cursor);
            }
            cursor = cursor.plusDays(1);
        }
        return workingDays;
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static final class LoadAccumulator {
        private BigDecimal hours = BigDecimal.ZERO;
        private final List<Long> taskIds = new ArrayList<>();
    }
}
