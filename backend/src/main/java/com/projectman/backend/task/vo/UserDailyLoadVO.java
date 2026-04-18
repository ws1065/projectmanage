package com.projectman.backend.task.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class UserDailyLoadVO {

    private Long userId;

    private String displayName;

    private LocalDate date;

    private BigDecimal allocatedHours;

    private BigDecimal loadPercent;

    private List<Long> taskIds = new ArrayList<>();
}
