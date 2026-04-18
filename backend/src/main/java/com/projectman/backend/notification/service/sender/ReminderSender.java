package com.projectman.backend.notification.service.sender;

import com.projectman.backend.notification.vo.ReminderCandidateVO;

import java.util.List;

public interface ReminderSender {

    String channel();

    int send(List<ReminderCandidateVO> candidates);
}
