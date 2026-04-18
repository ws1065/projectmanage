package com.projectman.backend.importer.service.adapter;

import com.projectman.backend.importer.enums.ImportSourceType;
import com.projectman.backend.importer.model.ImportRowDraft;
import com.projectman.backend.importer.service.ExternalImportAdapter;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Component
public class ZentaoImportAdapter implements ExternalImportAdapter {

    @Override
    public ImportSourceType sourceType() {
        return ImportSourceType.ZENTAO;
    }

    @Override
    public String displayName() {
        return "禅道适配接口";
    }

    @Override
    public boolean executable() {
        return false;
    }

    @Override
    public List<String> acceptedFileTypes() {
        return List.of(".json", ".sql");
    }

    @Override
    public List<ImportRowDraft> parse(MultipartFile file) {
        throw new UnsupportedOperationException("禅道导入当前仅预留接口，请按具体版本实现适配器。");
    }
}
