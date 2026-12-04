package com.codejudge.data.service;

import com.codejudge.data.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SubmissionRecoveryRunner implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger log = LoggerFactory.getLogger(SubmissionRecoveryRunner.class);
    private static final String RECOVERY_MESSAGE = "Server restarted during judge evaluation. Please resubmit.";

    private final SubmissionRepository submissionRepository;

    @Override
    @Transactional
    public void onApplicationEvent(ApplicationReadyEvent event) {
        int updated = submissionRepository.markPendingAsSystemError(RECOVERY_MESSAGE);
        if (updated > 0) {
            log.warn("Marked {} orphaned PENDING submission(s) as SYSTEM_ERROR on startup", updated);
        }
    }
}
