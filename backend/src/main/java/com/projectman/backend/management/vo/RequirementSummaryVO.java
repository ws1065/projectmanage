package com.projectman.backend.management.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class RequirementSummaryVO {

    private Long requirementId;

    private String requirementNo;

    private String title;

    private String requirementType;

    private String currentPhase;

    private String status;

    private String projectName;

    private String iterationName;

    private String owner;

    private double estimatedHours;

    private double actualHours;

    private int delayedTaskCount;

    private String plannedEndTime;
}
