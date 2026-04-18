package com.projectman.backend.task.service;

import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.task.dto.TaskUpsertRequest;
import com.projectman.backend.task.vo.TaskSummaryVO;

import java.util.List;

public interface TaskWorkspaceService {

    List<TaskSummaryVO> listTasks(Long requirementId, Long assigneeUserId, String status, String keyword);

    MutationResultVO saveTask(Long actorId, TaskUpsertRequest request);
}
