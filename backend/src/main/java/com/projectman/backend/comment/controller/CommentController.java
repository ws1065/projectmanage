package com.projectman.backend.comment.controller;

import com.projectman.backend.comment.dto.CommentCreateRequest;
import com.projectman.backend.comment.service.CommentService;
import com.projectman.backend.management.vo.MutationResultVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public MutationResultVO createComment(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                          @RequestBody CommentCreateRequest request) {
        return commentService.createComment(actorId, request);
    }
}
