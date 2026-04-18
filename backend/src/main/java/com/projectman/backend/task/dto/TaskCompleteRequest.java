package com.projectman.backend.task.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TaskCompleteRequest {

    private BigDecimal actualHours;

    private String delayReason;
}
