package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class PhaseEstimateVO {

    private String phase;

    private String owner;

    private double estimatedHours;
}
