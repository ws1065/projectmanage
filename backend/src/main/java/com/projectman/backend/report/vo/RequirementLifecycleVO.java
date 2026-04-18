package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class RequirementLifecycleVO {

    private Long requirementId;

    private String title;

    private String type;

    private String projectName;

    private String iterationName;

    private String owner;

    private String currentPhase;

    private String status;

    private double estimatedHours;

    private double actualHours;

    private int delayedTaskCount;

    private double bugFixHours;

    private String acceptanceTarget;

    private List<FocusTaskVO> focusTasks = new ArrayList<>();

    private List<RequirementLifecycleItemVO> items = new ArrayList<>();
}
