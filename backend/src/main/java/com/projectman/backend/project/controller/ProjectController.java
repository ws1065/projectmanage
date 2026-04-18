package com.projectman.backend.project.controller;

import com.projectman.backend.management.dto.IterationUpsertRequest;
import com.projectman.backend.management.dto.ProjectUpsertRequest;
import com.projectman.backend.management.service.ManagementMutationService;
import com.projectman.backend.management.service.ManagementQueryService;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.management.vo.ProjectOverviewVO;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ManagementQueryService managementQueryService;
    private final ManagementMutationService managementMutationService;
    private final PermissionService permissionService;

    public ProjectController(ManagementQueryService managementQueryService,
                             ManagementMutationService managementMutationService,
                             PermissionService permissionService) {
        this.managementQueryService = managementQueryService;
        this.managementMutationService = managementMutationService;
        this.permissionService = permissionService;
    }

    @GetMapping("/overview")
    public List<ProjectOverviewVO> listProjects(@RequestHeader(value = "X-User-Id", required = false) Long actorId) {
        permissionService.assertPermission(actorId, "VIEW_MANAGEMENT");
        return managementQueryService.listProjects();
    }

    @PostMapping
    public MutationResultVO createProject(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                          @RequestBody ProjectUpsertRequest request) {
        return managementMutationService.saveProject(actorId, request);
    }

    @PutMapping("/{projectId}")
    public MutationResultVO updateProject(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                          @PathVariable Long projectId,
                                          @RequestBody ProjectUpsertRequest request) {
        request.setId(projectId);
        return managementMutationService.saveProject(actorId, request);
    }

    @PostMapping("/iterations")
    public MutationResultVO createIteration(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                            @RequestBody IterationUpsertRequest request) {
        return managementMutationService.saveIteration(actorId, request);
    }

    @PutMapping("/iterations/{iterationId}")
    public MutationResultVO updateIteration(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                            @PathVariable Long iterationId,
                                            @RequestBody IterationUpsertRequest request) {
        request.setId(iterationId);
        return managementMutationService.saveIteration(actorId, request);
    }
}
