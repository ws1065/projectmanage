package com.projectman.backend.management.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class MutationResultVO {

    private Long id;

    private String entityType;

    private String message;
}
