package com.bookingscheduler.booking_scheduler.repository;

import com.bookingscheduler.booking_scheduler.dto.BookingSummaryDto;
import com.bookingscheduler.booking_scheduler.enums.BookingStatus;
import com.bookingscheduler.booking_scheduler.enums.SessionStatus;
import com.bookingscheduler.booking_scheduler.model.Booking;
import com.bookingscheduler.booking_scheduler.model.Session;
import com.bookingscheduler.booking_scheduler.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    boolean existsBySessionIdAndAttendeeIdAndStatus(UUID sessionId, UUID attendeeId, BookingStatus status);

    long countBySessionIdAndStatus(UUID sessionId, BookingStatus status);

    List<Booking> findByAttendeeId(UUID attendeeId);

    List<Booking> findBySessionIdAndStatus(UUID sessionId, BookingStatus bookingStatus);

    List<Booking> findByAttendeeIdAndStatusOrderByBookedAtDesc(UUID attendeeId, BookingStatus bookingStatus);

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.attendee
            WHERE b.session.id = :sessionId AND b.status = :status
            ORDER BY b.bookedAt ASC
            """)
    List<Booking> findSessionWithAttendee(@Param("sessionId") UUID sessionId, @Param("status") BookingStatus status);


    @Query("""
            SELECT new com.bookingscheduler.booking_scheduler.dto.BookingSummaryDto(
            b.id,
            s.title,
            s.startTime,
            b.status
            ) FROM  Booking b
            JOIN b.session s
            WHERE b.attendee.id = :attendeeId
            ORDER BY b.bookedAt DESC
            
            """)
    List<BookingSummaryDto> findBookingSummaryForUser(@Param("attendeeId") UUID attendeeId);

    @Query("""
            SELECT COUNT(b) FROM Booking b
                        JOIN b.session
                        WHERE b.session.host.id= :hostId AND b.status = :status
            """)
    long getBookingCountByHostIdAndStatus(
            @Param("hostId") UUID hostId,
            @Param("status") BookingStatus status);

    @Query("""
            SELECT DISTINCT b.attendee FROM Booking b
                        Join b.session s
                                    WHERE s.host.id=:hostId AND b.status = :status
            """)
    List<User> getDistinctUserBookingOnStatus(@Param("hostId") UUID hostId, @Param("status") BookingStatus status);

    @Query("""
            SELECT b.status,Count(b.status) FROM Booking b
                        WHERE b.session.id=:sessionId
                                    Group BY b.status
            """)
    List<Object[]> getBookingCountByStatus(@Param("sessionId") UUID sessionId);
}
