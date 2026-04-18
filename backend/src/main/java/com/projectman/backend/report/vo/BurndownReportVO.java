package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class BurndownReportVO {

    private String iterationName;

    private String scopeType;

    private double remainingHours;

    private double totalEstimatedHours;

    private double consumedHours;

    private int completionRate;

    private int delayedTaskCount;

    private String riskSummary;

    private String nextCheckpoint;

    private List<BurndownPointVO> records = new ArrayList<>();

    private List<PhaseEstimateVO> phases = new ArrayList<>();
}
