package com.projectman.backend.report.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AvailableMemberVO {

    private String name;

    private String role;

    private String availability;
}
