package com.bookingscheduler.booking_scheduler.dto;

import com.bookingscheduler.booking_scheduler.enums.SessionStatus;

import java.time.Instant;
import java.util.UUID;

public record SessionResponse(
        UUID id,
        UUID hostId,
        String title,
        String description,
        Instant startTime,
        Instant endTime,
        int totalCapacity,
        int confirmedCount,
        SessionStatus status
) {
}
