package com.example.ddoplus.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Placeholder for allocation cleanup scheduled job.
 */
@Component
@Slf4j
public class AllocationCleanupJob {

    // @Scheduled(cron = "${app.scheduler.allocation-cleanup.cron:0 0 3 * * ?}") // enable when needed
    public void runCleanup() {
        // No-op placeholder
    }
}
