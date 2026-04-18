package com.projectman.backend.comment.dto;

import lombok.Data;

@Data
public class CommentCreateRequest {

    private String entityType;

    private Long entityId;

    private Long requirementId;

    private Long taskId;

    private String content;
}
