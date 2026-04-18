package com.projectman.backend.session.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class SessionUserVO {

    private Long userId;

    private String username;

    private String displayName;

    private String teamName;

    private String roles;

    private List<String> permissions = new ArrayList<>();
}
