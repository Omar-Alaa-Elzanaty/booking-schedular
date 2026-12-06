package com.bookingscheduler.booking_scheduler.repository;

import com.bookingscheduler.booking_scheduler.enums.BookingStatus;
import com.bookingscheduler.booking_scheduler.enums.SessionStatus;
import com.bookingscheduler.booking_scheduler.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BookingRepository  extends JpaRepository<Booking, UUID> {
    boolean existsBySessionIdAndAttendeeIdAndStatus(UUID sessionId, UUID attendeeId, BookingStatus status);
    long countBySessionIdAndStatus(UUID sessionId, BookingStatus status);
    List<Booking> findByAttendeeId(UUID attendeeId);

    List<Booking> findBySessionIdAndStatus(UUID sessionId, BookingStatus bookingStatus);
}
