package com.bookingscheduler.booking_scheduler.event;

import java.time.Instant;
import java.util.UUID;

public record BookingConfirmedEvent(
        UUID bookingId,
        UUID sessionId,
        UUID attendeeId,
        Instant occurredAt
) {
}
