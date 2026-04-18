package com.projectman.backend.importer.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class ImportAdapterVO {

    private String sourceType;

    private String displayName;

    private boolean executable;

    private List<String> acceptedFileTypes = new ArrayList<>();

    private String description;
}
