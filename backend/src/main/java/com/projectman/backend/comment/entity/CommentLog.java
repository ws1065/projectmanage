package com.projectman.backend.comment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("comment_log")
public class CommentLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("entity_type")
    private String entityType;

    @TableField("entity_id")
    private Long entityId;

    @TableField("requirement_id")
    private Long requirementId;

    @TableField("task_id")
    private Long taskId;

    @TableField("action_type")
    private String actionType;

    @TableField("comment_type")
    private String commentType;

    @TableField("operator_user_id")
    private Long operatorUserId;

    private String content;

    @TableField("meta_json")
    private String metaJson;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
