package com.projectman.backend.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.projectman.backend.task.entity.Task;
import com.projectman.backend.task.vo.UserDailyLoadVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TaskService extends IService<Task> {

    Task findTask(Long taskId);

    Task startTask(Long taskId, Long operatorId);

    Task completeTask(Long taskId, Long operatorId, BigDecimal actualHours, String delayReason);

    List<UserDailyLoadVO> calculateDailyLoad(LocalDate startDate, LocalDate endDate);
}
