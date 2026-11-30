package com.bookingscheduler.booking_scheduler.repository;

import com.bookingscheduler.booking_scheduler.enums.SessionStatus;
import com.bookingscheduler.booking_scheduler.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByIdAndStatus(UUID id, SessionStatus status);
}
