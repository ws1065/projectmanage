package com.projectman.backend.notification.controller;

import com.projectman.backend.notification.dto.NotificationConfigUpsertRequest;
import com.projectman.backend.notification.service.NotificationService;
import com.projectman.backend.notification.vo.NotificationConfigVO;
import com.projectman.backend.notification.vo.ReminderCandidateVO;
import com.projectman.backend.notification.vo.ReminderDispatchResultVO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/configs")
    public List<NotificationConfigVO> listConfigs() {
        return notificationService.listConfigs();
    }

    @PostMapping("/configs")
    public NotificationConfigVO saveConfig(@RequestBody NotificationConfigUpsertRequest request) {
        return notificationService.saveConfig(request);
    }

    @GetMapping("/reminders/preview")
    public List<ReminderCandidateVO> previewReminders(
        @RequestParam(required = false)
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime at
    ) {
        return notificationService.previewReminders(at);
    }

    @PostMapping("/reminders/dispatch")
    public ReminderDispatchResultVO dispatchReminders(
        @RequestParam(required = false)
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime at
    ) {
        return notificationService.dispatchReminders(at);
    }
}
