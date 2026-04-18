package com.projectman.backend.notification.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class NotificationChannelStatusVO {

    private String channel;

    private boolean configured;

    private boolean dispatchEnabled;

    private String message;
}
