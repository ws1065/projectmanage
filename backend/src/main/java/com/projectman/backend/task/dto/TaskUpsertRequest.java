package com.projectman.backend.task.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TaskUpsertRequest {

    private Long id;

    private Long requirementId;

    private String title;

    private String description;

    private String taskType;

    private String phase;

    private Integer priority;

    private Long assigneeUserId;

    private Long reviewerUserId;

    private BigDecimal estimatedHours;

    private String plannedStartTime;

    private String plannedEndTime;
}
