package com.bookingscheduler.booking_scheduler.dto;

import com.bookingscheduler.booking_scheduler.enums.BookingStatus;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID sessionId,
        UUID attendeeId,
        BookingStatus status,
        Instant bookedAt,
        Instant cancelledAt
){

}
