package com.projectman.backend.importer.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ImportExecutionVO {

    private String batchNo;

    private String sourceType;

    private String status;

    private int totalCount;

    private int successCount;

    private int failureCount;

    private String message;
}
