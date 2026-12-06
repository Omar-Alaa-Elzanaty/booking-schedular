package com.bookingscheduler.booking_scheduler.validation;

import java.time.Instant;

public interface TimeRangeRequest {
    Instant startTime();
    Instant endTime();
}
