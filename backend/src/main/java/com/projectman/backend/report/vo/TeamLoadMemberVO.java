package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class TeamLoadMemberVO {

    private Long id;

    private String name;

    private String role;

    private List<String> projects = new ArrayList<>();

    private int averageLoad;

    private int peakLoad;

    private List<Integer> dailyLoads = new ArrayList<>();
}
