package com.projectman.backend.importer.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class ImportRowDraft {

    private int rowNumber;

    private String projectName;

    private String iterationName;

    private String requirementTitle;

    private String requirementType;

    private String taskTitle;

    private String taskType;

    private String assignee;

    private String collaboratorRole;

    private BigDecimal estimatedHours;

    private LocalDateTime plannedStartTime;

    private LocalDateTime plannedEndTime;

    private Integer priority;

    private String description;

    private String sourceSystem;

    private String externalId;

    private boolean valid;

    private List<String> errors = new ArrayList<>();
}
