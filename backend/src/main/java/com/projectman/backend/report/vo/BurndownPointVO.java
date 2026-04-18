package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class BurndownPointVO {

    private String date;

    private double remainingHours;

    private double completedHours;

    private double idealRemainingHours;
}
