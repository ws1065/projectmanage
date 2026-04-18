package com.projectman.backend.notification.dto;

import lombok.Data;

@Data
public class NotificationConfigUpsertRequest {

    private Long id;

    private String configName;

    private String channel;

    private String reminderLevel;

    private String offsetUnit;

    private Integer offsetValue;

    private Boolean repeatEnabled;

    private Integer repeatIntervalMinutes;

    private String scopeType;

    private Long scopeRefId;

    private String targetType;

    private Boolean enabled;
}
