package com.projectman.backend.importer.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ImportBatchVO {

    private Long id;

    private String sourceSystem;

    private String batchNo;

    private String fileName;

    private String status;

    private int totalCount;

    private int successCount;

    private int failureCount;

    private String errorMessage;

    private String createdAt;

    private String updatedAt;
}
