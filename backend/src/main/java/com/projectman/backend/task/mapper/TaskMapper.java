package com.projectman.backend.task.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectman.backend.task.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    @Select({
        "SELECT *",
        "FROM task",
        "WHERE deleted = 0",
        "  AND status != 'CANCELLED'",
        "  AND assignee_user_id IS NOT NULL",
        "  AND COALESCE(actual_end_time, planned_end_time) >= #{rangeStart}",
        "  AND COALESCE(actual_start_time, planned_start_time) <= #{rangeEnd}"
    })
    List<Task> selectForLoadRange(@Param("rangeStart") String rangeStart,
                                  @Param("rangeEnd") String rangeEnd);
}
