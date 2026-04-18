package com.projectman.backend.audit.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AuditLogVO {

    private Long id;

    private String entityType;

    private Long entityId;

    private Long requirementId;

    private Long taskId;

    private String actionType;

    private String commentType;

    private String operator;

    private String relatedTitle;

    private String content;

    private String createdAt;
}
