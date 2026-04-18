package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class OverloadedMemberVO {

    private String name;

    private String role;

    private int peakLoad;

    private String reason;
}
