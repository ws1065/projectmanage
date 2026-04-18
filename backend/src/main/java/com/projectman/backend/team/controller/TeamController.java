package com.projectman.backend.team.controller;

import com.projectman.backend.management.dto.TeamUpsertRequest;
import com.projectman.backend.management.service.ManagementMutationService;
import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.management.vo.TeamOverviewVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final ManagementQueryService managementQueryService;
    private final ManagementMutationService managementMutationService;

    public TeamController(ManagementQueryService managementQueryService,
                          ManagementMutationService managementMutationService) {
        this.managementQueryService = managementQueryService;
        this.managementMutationService = managementMutationService;
    }

    @GetMapping("/overview")
    public List<TeamOverviewVO> listTeams() {
        return managementQueryService.listTeams();
    }

    @PostMapping
    public MutationResultVO createTeam(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                       @RequestBody TeamUpsertRequest request) {
        return managementMutationService.saveTeam(actorId, request);
    }

    @PutMapping("/{teamId}")
    public MutationResultVO updateTeam(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                       @org.springframework.web.bind.annotation.PathVariable Long teamId,
                                       @RequestBody TeamUpsertRequest request) {
        request.setId(teamId);
        return managementMutationService.saveTeam(actorId, request);
    }
}
