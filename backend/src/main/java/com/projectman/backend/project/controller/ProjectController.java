package com.projectman.backend.project.controller;

import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.ProjectOverviewVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ManagementQueryService managementQueryService;

    public ProjectController(ManagementQueryService managementQueryService) {
        this.managementQueryService = managementQueryService;
    }

    @GetMapping("/overview")
    public List<ProjectOverviewVO> listProjects() {
        return managementQueryService.listProjects();
    }
}
