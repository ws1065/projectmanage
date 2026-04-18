package com.projectman.backend.requirement.controller;

import com.projectman.backend.management.dto.RequirementUpsertRequest;
import com.projectman.backend.management.service.ManagementMutationService;
import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.management.vo.RequirementSummaryVO;
import com.projectman.backend.report.service.DashboardQueryService;
import com.projectman.backend.report.vo.RequirementLifecycleVO;
import com.projectman.backend.session.service.PermissionService;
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
    private final PermissionService permissionService;

    public RequirementController(DashboardQueryService dashboardQueryService,
                                 ManagementQueryService managementQueryService,
                                 ManagementMutationService managementMutationService,
                                 PermissionService permissionService) {
        this.dashboardQueryService = dashboardQueryService;
        this.managementQueryService = managementQueryService;
        this.managementMutationService = managementMutationService;
        this.permissionService = permissionService;
    }

    @GetMapping
    public List<RequirementSummaryVO> listRequirements(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                       @RequestParam(required = false) String requirementType,
                                                       @RequestParam(required = false) String keyword) {
        permissionService.assertPermission(actorId, "VIEW_REQUIREMENTS");
        return managementQueryService.listRequirements(requirementType, keyword);
    }

    @GetMapping("/{requirementId}/lifecycle")
    public RequirementLifecycleVO getRequirementLifecycle(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                          @PathVariable Long requirementId) {
        permissionService.assertPermission(actorId, "VIEW_REQUIREMENTS");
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
