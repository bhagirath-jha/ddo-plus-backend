package com.example.ddoplus.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Placeholder for notification-related scheduled jobs.
 */
@Component
@Slf4j
public class NotificationScheduler {

    // @Scheduled(cron = "${app.scheduler.notification.cron:0 0 4 * * ?}") // enable when needed
    public void runNotificationJob() {
        // No-op placeholder
    }
}
