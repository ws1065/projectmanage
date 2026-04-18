package com.projectman.backend.notification.controller;

import com.projectman.backend.notification.dto.NotificationConfigUpsertRequest;
import com.projectman.backend.notification.service.NotificationService;
import com.projectman.backend.notification.vo.NotificationConfigVO;
import com.projectman.backend.notification.vo.NotificationChannelStatusVO;
import com.projectman.backend.notification.vo.NotificationChannelVerifyVO;
import com.projectman.backend.notification.vo.ReminderCandidateVO;
import com.projectman.backend.notification.vo.ReminderDispatchResultVO;
import com.projectman.backend.session.service.PermissionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final PermissionService permissionService;

    public NotificationController(NotificationService notificationService,
                                  PermissionService permissionService) {
        this.notificationService = notificationService;
        this.permissionService = permissionService;
    }

    @GetMapping("/configs")
    public List<NotificationConfigVO> listConfigs(@RequestHeader(value = "X-User-Id", required = false) Long actorId) {
        permissionService.assertPermission(actorId, "VIEW_NOTIFICATIONS");
        return notificationService.listConfigs();
    }

    @GetMapping("/channels/status")
    public List<NotificationChannelStatusVO> channelStatus(@RequestHeader(value = "X-User-Id", required = false) Long actorId) {
        permissionService.assertPermission(actorId, "VIEW_NOTIFICATION_CHANNELS");
        return notificationService.getChannelStatus();
    }

    @GetMapping("/channels/verify")
    public NotificationChannelVerifyVO verifyChannel(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                                     @RequestParam String channel) {
        permissionService.assertPermission(actorId, "VERIFY_NOTIFICATION_CHANNELS");
        return notificationService.verifyChannel(channel);
    }

    @PostMapping("/configs")
    public NotificationConfigVO saveConfig(@RequestHeader(value = "X-User-Id", required = false) Long actorId,
                                           @RequestBody NotificationConfigUpsertRequest request) {
        permissionService.assertPermission(actorId, "MANAGE_NOTIFICATIONS");
        return notificationService.saveConfig(request);
    }

    @GetMapping("/reminders/preview")
    public List<ReminderCandidateVO> previewReminders(
        @RequestHeader(value = "X-User-Id", required = false) Long actorId,
        @RequestParam(required = false)
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime at
    ) {
        permissionService.assertPermission(actorId, "VIEW_NOTIFICATIONS");
        return notificationService.previewReminders(at);
    }

    @PostMapping("/reminders/dispatch")
    public ReminderDispatchResultVO dispatchReminders(
        @RequestHeader(value = "X-User-Id", required = false) Long actorId,
        @RequestParam(required = false)
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime at
    ) {
        permissionService.assertPermission(actorId, "DISPATCH_NOTIFICATIONS");
        return notificationService.dispatchReminders(at);
    }
}
