package com.bookingscheduler.booking_scheduler.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class IdempotencyKeyRecord {
    @Id
    private UUID id;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "request_hash", nullable = false)
    private String requestHash;

    @Column(name = "booking_id",nullable = false)
    private UUID bookingId;

    @Column(name = "created_at",nullable = false)
    private Instant createdAt;
}
