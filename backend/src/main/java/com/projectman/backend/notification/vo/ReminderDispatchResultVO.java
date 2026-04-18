package com.projectman.backend.notification.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
public class ReminderDispatchResultVO {

    private int totalCandidates;

    private int dispatchedCount;

    private List<String> channels = new ArrayList<>();

    private String executedAt;

    private String summary;
}
