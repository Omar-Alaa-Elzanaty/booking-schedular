package com.bookingscheduler.booking_scheduler.dto;

import com.bookingscheduler.booking_scheduler.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest (
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Size(max = 150) String email,
        UserRole role,
        @NotBlank @Size(min = 6) String password
){}
