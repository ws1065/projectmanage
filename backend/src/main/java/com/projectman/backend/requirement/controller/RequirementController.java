package com.projectman.backend.requirement.controller;

import com.projectman.backend.report.service.DashboardQueryService;
import com.projectman.backend.report.vo.RequirementLifecycleVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    private final DashboardQueryService dashboardQueryService;

    public RequirementController(DashboardQueryService dashboardQueryService) {
        this.dashboardQueryService = dashboardQueryService;
    }

    @GetMapping("/{requirementId}/lifecycle")
    public RequirementLifecycleVO getRequirementLifecycle(@PathVariable Long requirementId) {
        return dashboardQueryService.getRequirementLifecycle(requirementId);
    }
}
