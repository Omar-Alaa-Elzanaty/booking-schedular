package com.bookingscheduler.booking_scheduler.dto;

import com.bookingscheduler.booking_scheduler.enums.BookingStatus;

import java.time.Instant;
import java.util.UUID;

public record BookingSummaryDto(
        UUID BookingId,
        String SessionTitle,
        Instant SessionStartTime,
        BookingStatus Status
) {
}
