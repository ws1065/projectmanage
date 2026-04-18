package com.projectman.backend.task.service.impl;

import com.projectman.backend.comment.entity.CommentLog;
import com.projectman.backend.comment.mapper.CommentLogMapper;
import com.projectman.backend.task.entity.Task;
import com.projectman.backend.task.enums.TaskStatus;
import com.projectman.backend.task.mapper.TaskMapper;
import com.projectman.backend.task.vo.UserDailyLoadVO;
import com.projectman.backend.user.entity.User;
import com.projectman.backend.user.mapper.UserMapper;
import com.projectman.backend.session.service.PermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private CommentLogMapper commentLogMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PermissionService permissionService;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Captor
    private ArgumentCaptor<CommentLog> commentLogCaptor;

    private Task baseTask;

    @BeforeEach
    void setUp() {
        baseTask = new Task()
            .setId(1L)
            .setRequirementId(1001L)
            .setAssigneeUserId(2001L)
            .setStatus(TaskStatus.TODO.getCode())
            .setEstimatedHours(BigDecimal.valueOf(8))
            .setPlannedStartTime(LocalDateTime.now().minusHours(1))
            .setPlannedEndTime(LocalDateTime.now().plusHours(8))
            .setDeleted(0);
    }

    @Test
    void shouldStartTaskAndWriteLifecycleLog() {
        when(taskMapper.selectById(1L)).thenReturn(baseTask, baseTask);

        Task result = taskService.startTask(1L, 2001L);

        assertEquals(TaskStatus.IN_PROGRESS.getCode(), result.getStatus());
        assertTrue(result.getActualStartTime() != null);
        verify(taskMapper).updateById(baseTask);
        verify(commentLogMapper).insert(commentLogCaptor.capture());
        assertEquals("START", commentLogCaptor.getValue().getActionType());
    }

    @Test
    void shouldRejectCompletionWithoutDelayReasonWhenTaskIsOverdue() {
        Task overdueTask = new Task()
            .setId(2L)
            .setRequirementId(1002L)
            .setAssigneeUserId(2001L)
            .setStatus(TaskStatus.IN_PROGRESS.getCode())
            .setEstimatedHours(BigDecimal.valueOf(6))
            .setActualStartTime(LocalDateTime.now().minusDays(2))
            .setPlannedStartTime(LocalDateTime.now().minusDays(2))
            .setPlannedEndTime(LocalDateTime.now().minusHours(1))
            .setDeleted(0);
        when(taskMapper.selectById(2L)).thenReturn(overdueTask);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> taskService.completeTask(2L, 2001L, BigDecimal.valueOf(5), null));

        assertEquals("任务已逾期，完成前必须填写延期原因", exception.getMessage());
        verify(taskMapper, never()).updateById(any(Task.class));
        verify(commentLogMapper, never()).insert(any(CommentLog.class));
    }

    @Test
    void shouldCompleteTaskWithDelayReasonAndPersistActualHours() {
        Task overdueTask = new Task()
            .setId(3L)
            .setRequirementId(1003L)
            .setAssigneeUserId(2001L)
            .setStatus(TaskStatus.IN_PROGRESS.getCode())
            .setEstimatedHours(BigDecimal.valueOf(10))
            .setActualStartTime(LocalDateTime.now().minusDays(1))
            .setPlannedStartTime(LocalDateTime.now().minusDays(1))
            .setPlannedEndTime(LocalDateTime.now().minusMinutes(5))
            .setDeleted(0);
        when(taskMapper.selectById(3L)).thenReturn(overdueTask, overdueTask);

        Task result = taskService.completeTask(3L, 2001L, BigDecimal.valueOf(7.5), "外部接口限流");

        assertEquals(TaskStatus.COMPLETED.getCode(), result.getStatus());
        assertEquals(BigDecimal.valueOf(7.50).setScale(2), result.getActualHours());
        assertEquals("外部接口限流", result.getDelayReason());
        verify(taskMapper).updateById(overdueTask);
        verify(commentLogMapper).insert(commentLogCaptor.capture());
        assertEquals("COMPLETE_WITH_DELAY", commentLogCaptor.getValue().getActionType());
    }

    @Test
    void shouldCalculateDailyLoadAcrossOverlappingTasks() {
        User user = new User()
            .setId(2001L)
            .setDisplayName("Ming")
            .setDeleted(0)
            .setEnabled(true);
        when(userMapper.selectList(any())).thenReturn(List.of(user));

        Task taskA = new Task()
            .setId(11L)
            .setAssigneeUserId(2001L)
            .setStatus(TaskStatus.IN_PROGRESS.getCode())
            .setEstimatedHours(BigDecimal.valueOf(16))
            .setPlannedStartTime(LocalDateTime.of(2026, 4, 20, 9, 0))
            .setPlannedEndTime(LocalDateTime.of(2026, 4, 21, 18, 0));
        Task taskB = new Task()
            .setId(12L)
            .setAssigneeUserId(2001L)
            .setStatus(TaskStatus.IN_PROGRESS.getCode())
            .setEstimatedHours(BigDecimal.valueOf(8))
            .setPlannedStartTime(LocalDateTime.of(2026, 4, 20, 9, 0))
            .setPlannedEndTime(LocalDateTime.of(2026, 4, 20, 18, 0));
        when(taskMapper.selectForLoadRange("2026-04-20 00:00:00", "2026-04-21 23:59:59"))
            .thenReturn(List.of(taskA, taskB));

        List<UserDailyLoadVO> result = taskService.calculateDailyLoad(
            LocalDate.of(2026, 4, 20),
            LocalDate.of(2026, 4, 21)
        );

        UserDailyLoadVO monday = result.stream()
            .filter(item -> item.getDate().equals(LocalDate.of(2026, 4, 20)))
            .findFirst()
            .orElseThrow();
        UserDailyLoadVO tuesday = result.stream()
            .filter(item -> item.getDate().equals(LocalDate.of(2026, 4, 21)))
            .findFirst()
            .orElseThrow();

        assertEquals(BigDecimal.valueOf(16.00).setScale(2), monday.getAllocatedHours());
        assertEquals(BigDecimal.valueOf(200.00).setScale(2), monday.getLoadPercent());
        assertEquals(BigDecimal.valueOf(8.00).setScale(2), tuesday.getAllocatedHours());
        assertEquals(BigDecimal.valueOf(100.00).setScale(2), tuesday.getLoadPercent());
        assertEquals(List.of(11L, 12L), monday.getTaskIds());
    }
}
