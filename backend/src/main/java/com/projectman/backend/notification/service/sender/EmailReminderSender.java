package com.projectman.backend.notification.service.sender;

import com.projectman.backend.notification.vo.ReminderCandidateVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmailReminderSender implements ReminderSender {

    private static final Logger log = LoggerFactory.getLogger(EmailReminderSender.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    public EmailReminderSender(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public int send(List<ReminderCandidateVO> candidates) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            candidates.forEach(candidate -> log.info("skip email reminder because mail sender is not configured: {}", candidate.getTitle()));
            return 0;
        }

        int successCount = 0;
        for (ReminderCandidateVO candidate : candidates) {
            if (candidate.getRecipient() == null || candidate.getRecipient().isBlank()) {
                log.info("skip email reminder because recipient is empty: {}", candidate.getTitle());
                continue;
            }
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(candidate.getRecipient());
                message.setSubject("[Projectman] " + candidate.getReminderType() + " - " + candidate.getTitle());
                message.setText(candidate.getMessage() + "\n范围: " + candidate.getScopeName() + "\n截止时间: " + candidate.getPlannedEndTime());
                mailSender.send(message);
                successCount++;
            } catch (Exception exception) {
                log.warn("send email reminder failed for task {}", candidate.getTargetId(), exception);
            }
        }
        return successCount;
    }
}
