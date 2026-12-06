package com.bookingscheduler.booking_scheduler.dto;

import com.bookingscheduler.booking_scheduler.validation.TimeRangeRequest;
import com.bookingscheduler.booking_scheduler.validation.ValidTimeRange;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.UUID;

@ValidTimeRange
public record CreateSessionRequest(
        @NotNull UUID hostId,
        @NotBlank @Size(max = 100) String title,
        @Size(max = 1000) String description,
        @NotNull @Future Instant startTime,
        @NotNull @Future Instant endTime,
        @Positive int totalCapacity
        ) implements TimeRangeRequest {}
