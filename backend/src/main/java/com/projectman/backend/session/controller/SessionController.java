package com.projectman.backend.session.controller;

import com.projectman.backend.session.service.PermissionService;
import com.projectman.backend.session.vo.SessionActorVO;
import com.projectman.backend.session.vo.SessionUserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/session")
public class SessionController {

    private final PermissionService permissionService;

    public SessionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping("/me")
    public SessionUserVO getCurrentUser(@RequestHeader(value = "X-User-Id", required = false) Long actorId) {
        return permissionService.getCurrentUser(actorId);
    }

    @GetMapping("/actors")
    public List<SessionActorVO> listActors() {
        return permissionService.listActors();
    }
}
