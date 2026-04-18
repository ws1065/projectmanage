package com.projectman.backend.notification.service;

import com.projectman.backend.notification.dto.NotificationConfigUpsertRequest;
import com.projectman.backend.notification.vo.NotificationChannelStatusVO;
import com.projectman.backend.notification.vo.NotificationChannelVerifyVO;
import com.projectman.backend.notification.vo.NotificationConfigVO;
import com.projectman.backend.notification.vo.ReminderCandidateVO;
import com.projectman.backend.notification.vo.ReminderDispatchResultVO;
import com.projectman.backend.notification.service.sender.LoggingReminderSender;
import com.projectman.backend.notification.service.sender.ReminderSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, ReminderSender> reminderSenders;
    private final LoggingReminderSender loggingReminderSender;
    private final boolean dispatchEnabled;
    private final String dingtalkWebhook;
    private final String mailHost;

    public NotificationService(JdbcTemplate jdbcTemplate,
                               List<ReminderSender> reminderSenders,
                               LoggingReminderSender loggingReminderSender,
                               @Value("${notification.dispatch.enabled:false}") boolean dispatchEnabled,
                               @Value("${notification.channels.dingtalk.webhook:}") String dingtalkWebhook,
                               @Value("${spring.mail.host:}") String mailHost) {
        this.jdbcTemplate = jdbcTemplate;
        this.reminderSenders = reminderSenders.stream().collect(Collectors.toMap(ReminderSender::channel, sender -> sender, (left, right) -> left));
        this.loggingReminderSender = loggingReminderSender;
        this.dispatchEnabled = dispatchEnabled;
        this.dingtalkWebhook = dingtalkWebhook;
        this.mailHost = mailHost;
    }

    public List<NotificationConfigVO> listConfigs() {
        return jdbcTemplate.query("""
            SELECT id, config_name, channel, reminder_level, offset_unit, offset_value,
                   repeat_enabled, repeat_interval_minutes, scope_type, scope_ref_id, target_type, enabled
            FROM notification_config
            ORDER BY id ASC
            """, (rs, rowNum) -> new NotificationConfigVO()
            .setId(rs.getLong("id"))
            .setConfigName(rs.getString("config_name"))
            .setChannel(rs.getString("channel"))
            .setReminderLevel(rs.getString("reminder_level"))
            .setOffsetUnit(rs.getString("offset_unit"))
            .setOffsetValue(rs.getInt("offset_value"))
            .setRepeatEnabled(rs.getInt("repeat_enabled") == 1)
            .setRepeatIntervalMinutes(getInteger(rs.getObject("repeat_interval_minutes")))
            .setScopeType(rs.getString("scope_type"))
            .setScopeRefId(getLong(rs.getObject("scope_ref_id")))
            .setTargetType(rs.getString("target_type"))
            .setEnabled(rs.getInt("enabled") == 1));
    }

    public NotificationConfigVO saveConfig(NotificationConfigUpsertRequest request) {
        validateRequest(request);
        if (request.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                var statement = connection.prepareStatement("""
                    INSERT INTO notification_config (
                        config_name, channel, reminder_level, offset_unit, offset_value,
                        repeat_enabled, repeat_interval_minutes, scope_type, scope_ref_id,
                        target_type, enabled, created_at, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """, new String[]{"id"});
                statement.setString(1, request.getConfigName().trim());
                statement.setString(2, request.getChannel().trim());
                statement.setString(3, request.getReminderLevel().trim());
                statement.setString(4, request.getOffsetUnit().trim());
                statement.setInt(5, request.getOffsetValue());
                statement.setInt(6, Boolean.TRUE.equals(request.getRepeatEnabled()) ? 1 : 0);
                if (request.getRepeatIntervalMinutes() == null) {
                    statement.setObject(7, null);
                } else {
                    statement.setInt(7, request.getRepeatIntervalMinutes());
                }
                statement.setString(8, request.getScopeType().trim());
                statement.setObject(9, request.getScopeRefId());
                statement.setString(10, request.getTargetType().trim());
                statement.setInt(11, Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0);
                return statement;
            }, keyHolder);
            Number key = keyHolder.getKey();
            if (key == null) {
                throw new IllegalStateException("提醒配置创建失败，未返回主键");
            }
            return findConfig(key.longValue());
        }

        jdbcTemplate.update("""
            UPDATE notification_config
            SET config_name = ?,
                channel = ?,
                reminder_level = ?,
                offset_unit = ?,
                offset_value = ?,
                repeat_enabled = ?,
                repeat_interval_minutes = ?,
                scope_type = ?,
                scope_ref_id = ?,
                target_type = ?,
                enabled = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """,
            request.getConfigName().trim(),
            request.getChannel().trim(),
            request.getReminderLevel().trim(),
            request.getOffsetUnit().trim(),
            request.getOffsetValue(),
            Boolean.TRUE.equals(request.getRepeatEnabled()) ? 1 : 0,
            request.getRepeatIntervalMinutes(),
            request.getScopeType().trim(),
            request.getScopeRefId(),
            request.getTargetType().trim(),
            Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0,
            request.getId());
        return findConfig(request.getId());
    }

    public List<ReminderCandidateVO> previewReminders(LocalDateTime at) {
        LocalDateTime effectiveTime = at == null ? LocalDateTime.now() : at;
        List<NotificationConfigVO> configs = listConfigs().stream()
            .filter(NotificationConfigVO::getEnabled)
            .toList();
        List<TaskReminderRow> activeTasks = jdbcTemplate.query("""
            SELECT t.id,
                   t.project_id,
                   t.iteration_id,
                   t.requirement_id,
                   t.title,
                   t.status,
                   t.planned_end_time,
                   COALESCE(u.display_name, '未分配') AS owner_name,
                   u.email,
                   u.ding_talk_user_id,
                   p.project_name,
                   i.iteration_name
            FROM task t
            JOIN project p ON p.id = t.project_id
            JOIN iteration i ON i.id = t.iteration_id
            LEFT JOIN user u ON u.id = t.assignee_user_id
            WHERE t.deleted = 0
              AND t.status != 'COMPLETED'
              AND t.status != 'CANCELLED'
              AND t.planned_end_time IS NOT NULL
            ORDER BY t.planned_end_time ASC
            """, (rs, rowNum) -> new TaskReminderRow(
            rs.getLong("id"),
            rs.getLong("project_id"),
            rs.getLong("iteration_id"),
            rs.getLong("requirement_id"),
            rs.getString("title"),
            rs.getString("status"),
            LocalDateTime.parse(rs.getString("planned_end_time"), DATE_TIME_FORMATTER),
            rs.getString("owner_name"),
            rs.getString("email"),
            rs.getString("ding_talk_user_id"),
            rs.getString("project_name"),
            rs.getString("iteration_name")
        ));

        List<ReminderCandidateVO> candidates = new ArrayList<>();
        for (NotificationConfigVO config : configs) {
            Duration offset = resolveOffset(config.getOffsetUnit(), config.getOffsetValue());
            for (TaskReminderRow task : activeTasks) {
                if (!matchesScope(config, task)) {
                    continue;
                }
                ReminderType reminderType = resolveReminderType(effectiveTime, task.plannedEndTime(), offset);
                if (reminderType == null) {
                    continue;
                }
                long dueInMinutes = Duration.between(effectiveTime, task.plannedEndTime()).toMinutes();
                candidates.add(new ReminderCandidateVO()
                    .setConfigId(config.getId())
                    .setConfigName(config.getConfigName())
                    .setChannel(config.getChannel())
                    .setReminderLevel(config.getReminderLevel())
                    .setTargetType("TASK")
                    .setTargetId(task.id())
                    .setTitle(task.title())
                    .setOwner(task.ownerName())
                    .setRecipient(resolveRecipient(config.getChannel(), task))
                    .setScopeName(task.projectName() + " / " + task.iterationName())
                    .setReminderType(reminderType.name())
                    .setPlannedEndTime(task.plannedEndTime().format(DATE_TIME_FORMATTER))
                    .setDueInMinutes(dueInMinutes)
                    .setMessage(buildReminderMessage(reminderType, task, dueInMinutes)));
            }
        }

        return candidates.stream()
            .sorted(Comparator.comparing(ReminderCandidateVO::getReminderType).thenComparing(ReminderCandidateVO::getPlannedEndTime))
            .toList();
    }

    public ReminderDispatchResultVO dispatchReminders(LocalDateTime at) {
        List<ReminderCandidateVO> candidates = previewReminders(at);
        int dispatchedCount = 0;
        Set<String> channels = new LinkedHashSet<>();
        for (Map.Entry<String, List<ReminderCandidateVO>> entry : candidates.stream().collect(Collectors.groupingBy(ReminderCandidateVO::getChannel)).entrySet()) {
            String channel = entry.getKey();
            ReminderSender sender = reminderSenders.getOrDefault(channel, loggingReminderSender);
            dispatchedCount += sender.send(entry.getValue());
            channels.add(channel);
        }

        return new ReminderDispatchResultVO()
            .setTotalCandidates(candidates.size())
            .setDispatchedCount(dispatchedCount)
            .setChannels(new ArrayList<>(channels))
            .setExecutedAt((at == null ? LocalDateTime.now() : at).format(DATE_TIME_FORMATTER))
            .setSummary(candidates.isEmpty() ? "当前没有可分发的提醒。" : "已完成提醒分发执行。");
    }

    public List<NotificationChannelStatusVO> getChannelStatus() {
        return List.of(
            new NotificationChannelStatusVO()
                .setChannel("EMAIL")
                .setConfigured(mailHost != null && !mailHost.isBlank())
                .setDispatchEnabled(dispatchEnabled)
                .setMessage(mailHost == null || mailHost.isBlank()
                    ? "未配置 SMTP host"
                    : "已配置 SMTP host: " + mailHost),
            new NotificationChannelStatusVO()
                .setChannel("DINGTALK")
                .setConfigured(dingtalkWebhook != null && !dingtalkWebhook.isBlank())
                .setDispatchEnabled(dispatchEnabled)
                .setMessage(dingtalkWebhook == null || dingtalkWebhook.isBlank()
                    ? "未配置 webhook"
                    : "已配置钉钉 webhook")
        );
    }

    public NotificationChannelVerifyVO verifyChannel(String channel) {
        if (channel == null || channel.isBlank()) {
            throw new IllegalArgumentException("channel 不能为空");
        }
        return switch (channel.trim().toUpperCase()) {
            case "EMAIL" -> new NotificationChannelVerifyVO()
                .setChannel("EMAIL")
                .setAvailable(mailHost != null && !mailHost.isBlank())
                .setMessage(mailHost == null || mailHost.isBlank()
                    ? "邮件通道未配置 SMTP，当前无法做真实外发验证。"
                    : "邮件通道配置存在，可继续使用真实收件箱做联通性验证。");
            case "DINGTALK" -> new NotificationChannelVerifyVO()
                .setChannel("DINGTALK")
                .setAvailable(dingtalkWebhook != null && !dingtalkWebhook.isBlank())
                .setMessage(dingtalkWebhook == null || dingtalkWebhook.isBlank()
                    ? "钉钉通道未配置 webhook，当前无法做真实外发验证。"
                    : "钉钉 webhook 已配置，可继续使用测试群机器人做联通性验证。");
            default -> throw new IllegalArgumentException("不支持的提醒通道");
        };
    }

    @Scheduled(cron = "${notification.dispatch.cron:0 */30 * * * *}")
    public void scheduledDispatch() {
        if (!dispatchEnabled) {
            return;
        }
        ReminderDispatchResultVO result = dispatchReminders(LocalDateTime.now());
        log.info("scheduled reminder dispatch finished: candidates={}, dispatched={}", result.getTotalCandidates(), result.getDispatchedCount());
    }

    private ReminderType resolveReminderType(LocalDateTime effectiveTime, LocalDateTime plannedEndTime, Duration offset) {
        if (effectiveTime.isAfter(plannedEndTime)) {
            return ReminderType.OVERDUE;
        }
        if (!effectiveTime.isBefore(plannedEndTime.minus(offset))) {
            return ReminderType.UPCOMING;
        }
        return null;
    }

    private boolean matchesScope(NotificationConfigVO config, TaskReminderRow task) {
        return switch (config.getScopeType()) {
            case "ALL" -> true;
            case "PROJECT" -> config.getScopeRefId() != null && config.getScopeRefId().equals(task.projectId());
            case "ITERATION" -> config.getScopeRefId() != null && config.getScopeRefId().equals(task.iterationId());
            case "REQUIREMENT" -> config.getScopeRefId() != null && config.getScopeRefId().equals(task.requirementId());
            default -> true;
        };
    }

    private Duration resolveOffset(String unit, Integer value) {
        int safeValue = value == null || value <= 0 ? 1 : value;
        return switch (unit) {
            case "MINUTE" -> Duration.ofMinutes(safeValue);
            case "DAY" -> Duration.ofDays(safeValue);
            default -> Duration.ofHours(safeValue);
        };
    }

    private String buildReminderMessage(ReminderType reminderType, TaskReminderRow task, long dueInMinutes) {
        if (reminderType == ReminderType.OVERDUE) {
            return "任务「" + task.title() + "」已逾期，请补充延期说明或尽快完成。";
        }
        long hours = Math.max(1, dueInMinutes / 60);
        return "任务「" + task.title() + "」将在约 " + hours + " 小时后到期，请提前关注。";
    }

    private String resolveRecipient(String channel, TaskReminderRow task) {
        return switch (channel) {
            case "EMAIL" -> task.email();
            case "DINGTALK" -> task.dingTalkUserId();
            default -> task.email() != null ? task.email() : task.dingTalkUserId();
        };
    }

    private NotificationConfigVO findConfig(Long id) {
        return jdbcTemplate.queryForObject("""
            SELECT id, config_name, channel, reminder_level, offset_unit, offset_value,
                   repeat_enabled, repeat_interval_minutes, scope_type, scope_ref_id, target_type, enabled
            FROM notification_config
            WHERE id = ?
            """, (rs, rowNum) -> new NotificationConfigVO()
            .setId(rs.getLong("id"))
            .setConfigName(rs.getString("config_name"))
            .setChannel(rs.getString("channel"))
            .setReminderLevel(rs.getString("reminder_level"))
            .setOffsetUnit(rs.getString("offset_unit"))
            .setOffsetValue(rs.getInt("offset_value"))
            .setRepeatEnabled(rs.getInt("repeat_enabled") == 1)
            .setRepeatIntervalMinutes(getInteger(rs.getObject("repeat_interval_minutes")))
            .setScopeType(rs.getString("scope_type"))
            .setScopeRefId(getLong(rs.getObject("scope_ref_id")))
            .setTargetType(rs.getString("target_type"))
            .setEnabled(rs.getInt("enabled") == 1), id);
    }

    private void validateRequest(NotificationConfigUpsertRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("提醒配置不能为空");
        }
        if (isBlank(request.getConfigName()) || isBlank(request.getChannel()) || isBlank(request.getReminderLevel())
            || isBlank(request.getOffsetUnit()) || isBlank(request.getScopeType()) || isBlank(request.getTargetType())) {
            throw new IllegalArgumentException("提醒配置字段不完整");
        }
        if (request.getOffsetValue() == null || request.getOffsetValue() <= 0) {
            throw new IllegalArgumentException("提醒提前量必须大于 0");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Integer getInteger(Object value) {
        return value == null ? null : ((Number) value).intValue();
    }

    private Long getLong(Object value) {
        return value == null ? null : ((Number) value).longValue();
    }

    private enum ReminderType {
        UPCOMING,
        OVERDUE
    }

    private record TaskReminderRow(Long id,
                                   Long projectId,
                                   Long iterationId,
                                   Long requirementId,
                                   String title,
                                   String status,
                                   LocalDateTime plannedEndTime,
                                   String ownerName,
                                   String email,
                                   String dingTalkUserId,
                                   String projectName,
                                   String iterationName) {
    }
}
