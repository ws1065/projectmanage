package com.projectman.backend.management.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class TeamOverviewVO {

    private Long teamId;

    private String teamCode;

    private String teamName;

    private String description;

    private int memberCount;

    private int activeProjectCount;

    private List<TeamMemberVO> members = new ArrayList<>();
}
