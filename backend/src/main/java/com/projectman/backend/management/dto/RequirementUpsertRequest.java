package com.projectman.backend.management.dto;

import lombok.Data;

@Data
public class RequirementUpsertRequest {

    private Long id;

    private Long projectId;

    private Long iterationId;

    private String requirementType;

    private String title;

    private String description;

    private Long ownerUserId;

    private String currentPhase;

    private String status;

    private Integer priority;

    private String plannedStartTime;

    private String plannedEndTime;
}
