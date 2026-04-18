package com.projectman.backend.importer.service.adapter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projectman.backend.importer.enums.ImportSourceType;
import com.projectman.backend.importer.model.ImportRowDraft;
import com.projectman.backend.importer.service.ExternalImportAdapter;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class GitImportAdapter implements ExternalImportAdapter {

    private final ObjectMapper objectMapper;

    public GitImportAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ImportSourceType sourceType() {
        return ImportSourceType.GIT;
    }

    @Override
    public String displayName() {
        return "Git 结构化导入";
    }

    @Override
    public boolean executable() {
        return true;
    }

    @Override
    public List<String> acceptedFileTypes() {
        return List.of(".json");
    }

    @Override
    public List<ImportRowDraft> parse(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream()) {
            List<Map<String, Object>> rows = objectMapper.readValue(inputStream, new TypeReference<>() {
            });
            List<ImportRowDraft> drafts = new ArrayList<>();
            int rowIndex = 1;
            for (Map<String, Object> row : rows) {
                ImportRowDraft draft = ImportParsingSupport.fromMap(rowIndex, row);
                draft.setSourceSystem(draft.getSourceSystem() == null ? "GIT" : draft.getSourceSystem());
                ImportParsingSupport.validateDraft(draft);
                drafts.add(draft);
                rowIndex++;
            }
            return drafts;
        }
    }
}
