package com.bookingscheduler.booking_scheduler.config;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "schedular.booking")
public record SchedulerBookingProperties(
        @Positive int cancellationCutoffHours,
        @Positive long completionJobDelayMs
) {
}
