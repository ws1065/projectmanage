package com.projectman.backend.management.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class IterationSummaryVO {

    private Long iterationId;

    private String iterationCode;

    private String iterationName;

    private String iterationType;

    private String status;

    private String plannedStartDate;

    private String plannedEndDate;
}
