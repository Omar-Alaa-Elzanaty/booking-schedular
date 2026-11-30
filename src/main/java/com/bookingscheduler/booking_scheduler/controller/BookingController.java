package com.bookingscheduler.booking_scheduler.controller;

import com.bookingscheduler.booking_scheduler.dto.BookingResponse;
import com.bookingscheduler.booking_scheduler.dto.CreateBookingRequest;
import com.bookingscheduler.booking_scheduler.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request) {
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
        return ResponseEntity.ok(bookingService.getBookingsByAttendee(attendeeId));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable("bookingId") UUID bookingId) {
        return ResponseEntity.ok(bookingService.getBookingById(bookingId));
    }
}