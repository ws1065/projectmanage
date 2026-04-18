package com.projectman.backend.notification.service.sender;

import com.projectman.backend.notification.vo.ReminderCandidateVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LoggingReminderSender implements ReminderSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingReminderSender.class);

    @Override
    public String channel() {
        return "LOG";
    }

    @Override
    public int send(List<ReminderCandidateVO> candidates) {
        candidates.forEach(candidate -> log.info("dispatch reminder fallback: [{}] {} -> {}", candidate.getChannel(), candidate.getTitle(), candidate.getMessage()));
        return candidates.size();
    }
}
