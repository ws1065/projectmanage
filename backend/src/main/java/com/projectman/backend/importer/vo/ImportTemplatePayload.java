package com.projectman.backend.importer.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ImportTemplatePayload {

    private String fileName;

    private String contentType;

    private byte[] content;
}
