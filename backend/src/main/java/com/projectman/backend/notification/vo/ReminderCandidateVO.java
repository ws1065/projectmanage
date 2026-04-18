package com.projectman.backend.notification.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ReminderCandidateVO {

    private Long configId;

    private String configName;

    private String channel;

    private String reminderLevel;

    private String targetType;

    private Long targetId;

    private String title;

    private String owner;

    private String recipient;

    private String scopeName;

    private String reminderType;

    private String plannedEndTime;

    private Long dueInMinutes;

    private String message;
}
