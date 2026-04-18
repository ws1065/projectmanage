package com.projectman.backend.management.dto;

import lombok.Data;

@Data
public class ProjectUpsertRequest {

    private Long id;

    private String projectCode;

    private String projectName;

    private Long teamId;

    private Long ownerUserId;

    private String projectType;

    private String status;

    private String description;

    private String plannedStartDate;

    private String plannedEndDate;
}
