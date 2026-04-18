package com.projectman.backend.comment.controller;

import com.projectman.backend.comment.dto.CommentCreateRequest;
import com.projectman.backend.comment.service.CommentService;
import com.projectman.backend.management.vo.MutationResultVO;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;
    private final PermissionService permissionService;

    public CommentController(CommentService commentService,
                             PermissionService permissionService) {
        this.commentService = commentService;
        this.permissionService = permissionService;
    }

    @PostMapping
    public MutationResultVO createComment(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                          @RequestBody CommentCreateRequest request) {
        permissionService.assertPermission(actorId, "VIEW_REQUIREMENTS");
        return commentService.createComment(actorId, request);
    }
}
