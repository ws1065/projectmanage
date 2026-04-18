package com.projectman.backend.requirement.controller;

import com.projectman.backend.management.dto.RequirementUpsertRequest;
import com.projectman.backend.management.service.ManagementMutationService;
import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.management.vo.RequirementSummaryVO;
import com.projectman.backend.report.service.DashboardQueryService;
import com.projectman.backend.report.vo.RequirementLifecycleVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    private final DashboardQueryService dashboardQueryService;
    private final ManagementQueryService managementQueryService;
    private final ManagementMutationService managementMutationService;

    public RequirementController(DashboardQueryService dashboardQueryService,
                                 ManagementQueryService managementQueryService,
                                 ManagementMutationService managementMutationService) {
        this.dashboardQueryService = dashboardQueryService;
        this.managementQueryService = managementQueryService;
        this.managementMutationService = managementMutationService;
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

    @PostMapping
    public MutationResultVO createRequirement(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                              @RequestBody RequirementUpsertRequest request) {
        return managementMutationService.saveRequirement(actorId, request);
    }

    @PutMapping("/{requirementId}")
    public MutationResultVO updateRequirement(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                              @PathVariable Long requirementId,
                                              @RequestBody RequirementUpsertRequest request) {
        request.setId(requirementId);
        return managementMutationService.saveRequirement(actorId, request);
    }
}
