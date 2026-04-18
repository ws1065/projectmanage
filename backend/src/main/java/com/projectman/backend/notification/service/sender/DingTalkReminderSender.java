package com.projectman.backend.notification.service.sender;

import com.projectman.backend.notification.vo.ReminderCandidateVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class DingTalkReminderSender implements ReminderSender {

    private static final Logger log = LoggerFactory.getLogger(DingTalkReminderSender.class);

    private final String webhook;
    private final RestClient restClient;

    public DingTalkReminderSender(@Value("${notification.channels.dingtalk.webhook:}") String webhook) {
        this.webhook = webhook;
        this.restClient = RestClient.create();
    }

    @Override
    public String channel() {
        return "DINGTALK";
    }

    @Override
    public int send(List<ReminderCandidateVO> candidates) {
        if (webhook == null || webhook.isBlank()) {
            candidates.forEach(candidate -> log.info("skip dingtalk send because webhook is missing: {}", candidate.getTitle()));
            return 0;
        }

        int successCount = 0;
        for (ReminderCandidateVO candidate : candidates) {
            try {
                restClient.post()
                    .uri(webhook)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                        "msgtype", "text",
                        "text", Map.of("content", candidate.getMessage() + "\n负责人: " + candidate.getOwner()
                            + "\n范围: " + candidate.getScopeName()
                            + "\n截止时间: " + candidate.getPlannedEndTime())
                    ))
                    .retrieve()
                    .toBodilessEntity();
                successCount++;
            } catch (Exception exception) {
                log.warn("send dingtalk reminder failed for task {}", candidate.getTargetId(), exception);
            }
        }
        return successCount;
    }
}
