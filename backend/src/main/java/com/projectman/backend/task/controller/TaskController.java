package com.projectman.backend.task.controller;

import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.session.service.PermissionService;
import com.projectman.backend.task.dto.TaskCompleteRequest;
import com.projectman.backend.task.dto.TaskUpsertRequest;
import com.projectman.backend.task.entity.Task;
import com.projectman.backend.task.service.TaskService;
import com.projectman.backend.task.service.TaskWorkspaceService;
import com.projectman.backend.task.vo.TaskSummaryVO;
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
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskWorkspaceService taskWorkspaceService;
    private final TaskService taskService;
    private final PermissionService permissionService;

    public TaskController(TaskWorkspaceService taskWorkspaceService,
                          TaskService taskService,
                          PermissionService permissionService) {
        this.taskWorkspaceService = taskWorkspaceService;
        this.taskService = taskService;
        this.permissionService = permissionService;
    }

    @GetMapping
    public List<TaskSummaryVO> listTasks(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                         @RequestParam(required = false) Long requirementId,
                                         @RequestParam(required = false) Long assigneeUserId,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String keyword) {
        permissionService.assertPermission(actorId, "VIEW_TASKS");
        return taskWorkspaceService.listTasks(requirementId, assigneeUserId, status, keyword);
    }

    @GetMapping("/{taskId}")
    public Task getTask(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                        @PathVariable Long taskId) {
        permissionService.assertPermission(actorId, "VIEW_TASKS");
        return taskService.findTask(taskId);
    }

    @PostMapping
    public MutationResultVO createTask(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                       @RequestBody TaskUpsertRequest request) {
        return taskWorkspaceService.saveTask(actorId, request);
    }

    @PutMapping("/{taskId}")
    public MutationResultVO updateTask(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                       @PathVariable Long taskId,
                                       @RequestBody TaskUpsertRequest request) {
        request.setId(taskId);
        return taskWorkspaceService.saveTask(actorId, request);
    }

    @PostMapping("/{taskId}/start")
    public Task startTask(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                          @PathVariable Long taskId) {
        return taskService.startTask(taskId, actorId);
    }

    @PostMapping("/{taskId}/complete")
    public Task completeTask(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                             @PathVariable Long taskId,
                             @RequestBody(required = false) TaskCompleteRequest request) {
        TaskCompleteRequest payload = request == null ? new TaskCompleteRequest() : request;
        return taskService.completeTask(taskId, actorId, payload.getActualHours(), payload.getDelayReason());
    }
}
