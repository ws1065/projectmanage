package com.projectman.backend.management.dto;

import lombok.Data;

@Data
public class TeamUpsertRequest {

    private Long id;

    private String teamCode;

    private String teamName;

    private String description;
}
