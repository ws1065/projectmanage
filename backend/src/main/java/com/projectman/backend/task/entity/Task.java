package com.projectman.backend.task.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("task")
public class Task {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("requirement_id")
    private Long requirementId;

    @TableField("parent_task_id")
    private Long parentTaskId;

    @TableField("project_id")
    private Long projectId;

    @TableField("iteration_id")
    private Long iterationId;

    private String title;

    private String description;

    @TableField("task_type")
    private String taskType;

    private String phase;

    private String status;

    private Integer priority;

    @TableField("assignee_user_id")
    private Long assigneeUserId;

    @TableField("reporter_user_id")
    private Long reporterUserId;

    @TableField("reviewer_user_id")
    private Long reviewerUserId;

    @TableField("estimated_hours")
    private BigDecimal estimatedHours;

    @TableField("actual_hours")
    private BigDecimal actualHours;

    @TableField("planned_start_time")
    private LocalDateTime plannedStartTime;

    @TableField("planned_end_time")
    private LocalDateTime plannedEndTime;

    @TableField("actual_start_time")
    private LocalDateTime actualStartTime;

    @TableField("actual_end_time")
    private LocalDateTime actualEndTime;

    @TableField("overdue_flag")
    private Boolean overdueFlag;

    @TableField("delay_reason")
    private String delayReason;

    @TableField("source_system")
    private String sourceSystem;

    @TableField("external_id")
    private String externalId;

    private Integer deleted;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
