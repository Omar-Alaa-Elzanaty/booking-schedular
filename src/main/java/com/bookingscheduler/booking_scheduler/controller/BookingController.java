package com.bookingscheduler.booking_scheduler.controller;

import com.bookingscheduler.booking_scheduler.dto.BookingResponse;
import com.bookingscheduler.booking_scheduler.dto.CreateBookingRequest;
import com.bookingscheduler.booking_scheduler.exception.BusinessRuleException;
import com.bookingscheduler.booking_scheduler.model.IdempotencyKeyRecord;
import com.bookingscheduler.booking_scheduler.repository.IdempotencyKeyRepository;
import com.bookingscheduler.booking_scheduler.service.BookingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService bookingService;
    private final IdempotencyKeyRepository idempotencyKeyRepository;

    public BookingController(BookingService bookingService, IdempotencyKeyRepository idempotencyKeyRepository) {
        this.bookingService = bookingService;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @RequestHeader(value = "Idempotency_key", required = false) String idempotencyKey) {
        String payloadFingerPrint = request.sessionId() + ":" + request.attendeeId();

        if (idempotencyKey != null && !idempotencyKey.isBlank()){
            Optional<IdempotencyKeyRecord> existing = idempotencyKeyRepository.findByIdempotencyKey(idempotencyKey);
            if(existing.isPresent()){
                IdempotencyKeyRecord record = existing.get();
                if(!record.getRequestHash().equals(payloadFingerPrint)){
                    throw new BusinessRuleException("Idempotency key record has been changed!");
                }
                return getBookingById(record.getBookingId());
            }
        }

            BookingResponse created = bookingService.createBooking(request);
        return ResponseEntity
                .created(URI.create("/api/v1/bookings/" + created.id()))
                .body(created);
    }

    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable("bookingId") UUID bookingId) {
        BookingResponse cancelled = bookingService.cancelBooking(bookingId);
        return ResponseEntity
                .ok(cancelled);
    }

    @GetMapping("/attendee/{attendeeId}")
    public ResponseEntity<List<BookingResponse>> getBookingsByAttendee(@PathVariable UUID attendeeId) {
        log.info(Thread.currentThread().toString());
        return ResponseEntity.ok(bookingService.getBookingsByAttendee(attendeeId));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable("bookingId") UUID bookingId) {
        return ResponseEntity.ok(bookingService.getBookingById(bookingId));
    }
}