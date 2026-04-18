package com.projectman.backend.importer.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class ImportPreviewRowVO {

    private int rowNumber;

    private String requirementTitle;

    private String taskTitle;

    private String assignee;

    private String taskType;

    private boolean valid;

    private List<String> errors = new ArrayList<>();
}
