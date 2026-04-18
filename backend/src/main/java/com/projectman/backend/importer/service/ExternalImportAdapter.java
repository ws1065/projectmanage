package com.projectman.backend.importer.service;

import com.projectman.backend.importer.enums.ImportSourceType;
import com.projectman.backend.importer.model.ImportRowDraft;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ExternalImportAdapter {

    ImportSourceType sourceType();

    String displayName();

    boolean executable();

    List<String> acceptedFileTypes();

    List<ImportRowDraft> parse(MultipartFile file) throws Exception;
}
