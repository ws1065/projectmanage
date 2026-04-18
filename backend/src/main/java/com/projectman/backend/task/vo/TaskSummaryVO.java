package com.projectman.backend.task.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class TaskSummaryVO {

    private Long taskId;

    private Long requirementId;

    private String requirementTitle;

    private String projectName;

    private String iterationName;

    private String title;

    private String taskType;

    private String phase;

    private String status;

    private Integer priority;

    private String assignee;

    private Double estimatedHours;

    private Double actualHours;

    private String plannedStartTime;

    private String plannedEndTime;

    private String actualStartTime;

    private String actualEndTime;

    private Boolean overdueFlag;

    private String delayReason;
}
