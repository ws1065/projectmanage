package com.projectman.backend.management.dto;

import lombok.Data;

@Data
public class IterationUpsertRequest {

    private Long id;

    private Long projectId;

    private String iterationCode;

    private String iterationName;

    private String iterationType;

    private String status;

    private Long ownerUserId;

    private String plannedStartDate;

    private String plannedEndDate;

    private String description;
}
