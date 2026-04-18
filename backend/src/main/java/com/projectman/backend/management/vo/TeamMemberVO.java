package com.projectman.backend.management.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class TeamMemberVO {

    private Long userId;

    private String displayName;

    private String email;

    private String roles;
}
