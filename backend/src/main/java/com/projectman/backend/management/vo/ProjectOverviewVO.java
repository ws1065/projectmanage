package com.projectman.backend.management.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class ProjectOverviewVO {

    private Long projectId;

    private String projectCode;

    private String projectName;

    private String projectType;

    private String status;

    private String teamName;

    private String owner;

    private int requirementCount;

    private List<IterationSummaryVO> iterations = new ArrayList<>();
}
