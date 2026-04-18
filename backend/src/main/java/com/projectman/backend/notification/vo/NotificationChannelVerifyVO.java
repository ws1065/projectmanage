package com.projectman.backend.notification.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class NotificationChannelVerifyVO {

    private String channel;

    private boolean available;

    private String message;
}
