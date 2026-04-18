package com.projectman.backend.team.controller;

import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.TeamOverviewVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final ManagementQueryService managementQueryService;

    public TeamController(ManagementQueryService managementQueryService) {
        this.managementQueryService = managementQueryService;
    }

    @GetMapping("/overview")
    public List<TeamOverviewVO> listTeams() {
        return managementQueryService.listTeams();
    }
}
