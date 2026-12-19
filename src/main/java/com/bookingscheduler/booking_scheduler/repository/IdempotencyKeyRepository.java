package com.bookingscheduler.booking_scheduler.repository;

import com.bookingscheduler.booking_scheduler.model.IdempotencyKeyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKeyRecord, UUID> {
    Optional<IdempotencyKeyRecord> findByIdempotencyKey(String idempotencyKey);
}
