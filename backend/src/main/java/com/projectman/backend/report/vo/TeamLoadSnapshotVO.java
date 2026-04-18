package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class TeamLoadSnapshotVO {

    private String teamCode;

    private String teamName;

    private String monthLabel;

    private int averageLoad;

    private int peakLoad;

    private int freeThreshold;

    private List<String> calendar = new ArrayList<>();

    private List<TeamLoadMemberVO> members = new ArrayList<>();

    private List<String> insights = new ArrayList<>();

    private List<AvailableMemberVO> freeMembers = new ArrayList<>();

    private List<OverloadedMemberVO> overloadedMembers = new ArrayList<>();
}
