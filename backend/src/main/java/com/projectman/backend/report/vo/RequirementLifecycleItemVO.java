package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class RequirementLifecycleItemVO {

    private String id;

    private String occurredAt;

    private String title;

    private String phase;

    private String type;

    private String operator;

    private String status;

    private String description;
}
