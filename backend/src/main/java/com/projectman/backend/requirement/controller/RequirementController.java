package com.projectman.backend.requirement.controller;

import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.RequirementSummaryVO;
import com.projectman.backend.report.service.DashboardQueryService;
import com.projectman.backend.report.vo.RequirementLifecycleVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    private final DashboardQueryService dashboardQueryService;
    private final ManagementQueryService managementQueryService;

    public RequirementController(DashboardQueryService dashboardQueryService,
                                 ManagementQueryService managementQueryService) {
        this.dashboardQueryService = dashboardQueryService;
        this.managementQueryService = managementQueryService;
    }

    @GetMapping
    public List<RequirementSummaryVO> listRequirements(@RequestParam(required = false) String requirementType,
                                                       @RequestParam(required = false) String keyword) {
        return managementQueryService.listRequirements(requirementType, keyword);
    }

    @GetMapping("/{requirementId}/lifecycle")
    public RequirementLifecycleVO getRequirementLifecycle(@PathVariable Long requirementId) {
        return dashboardQueryService.getRequirementLifecycle(requirementId);
    }
}
