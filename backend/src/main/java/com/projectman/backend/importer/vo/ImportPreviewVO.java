package com.projectman.backend.importer.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class ImportPreviewVO {

    private String sourceType;

    private int totalRows;

    private int validRows;

    private int invalidRows;

    private String message;

    private List<ImportPreviewRowVO> rows = new ArrayList<>();
}
