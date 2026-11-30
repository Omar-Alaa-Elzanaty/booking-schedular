package com.bookingscheduler.booking_scheduler.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateBookingRequest (
        @NotNull UUID sessionId,
        @NotNull UUID attendeeId
){}
