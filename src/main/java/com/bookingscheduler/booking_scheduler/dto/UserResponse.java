package com.bookingscheduler.booking_scheduler.dto;

import com.bookingscheduler.booking_scheduler.enums.AccountStatus;
import com.bookingscheduler.booking_scheduler.enums.UserRole;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        UserRole role,
        AccountStatus status
) {
}
