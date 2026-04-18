package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class FocusTaskVO {

    private String id;

    private String title;

    private String owner;

    private String status;

    private String eta;

    private String riskLevel;
}
