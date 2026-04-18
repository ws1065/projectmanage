package com.projectman.backend.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.projectman.backend.comment.entity.CommentLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentLogMapper extends BaseMapper<CommentLog> {
}
