package com.bookingscheduler.booking_scheduler.model;

import com.bookingscheduler.booking_scheduler.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "booking",
        indexes = {
                @Index(name = "idx_bookings_session_stats", columnList = "session_id, status"),
                @Index(name = "idx_bookings_attendee", columnList = "attendee_id")
        }
)
@Getter
@Setter
@NoArgsConstructor()
public class Booking extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false, updatable = false)
    private Session session;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendee_id")
    private User attendee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @CreatedDate
    @Column(name = "booked_at", nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Instant bookedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    public void cancel(Instant now) {
        if (this.status == BookingStatus.CANCELLED) {
            return;
        }

        this.status = BookingStatus.CANCELLED;
        this.cancelledAt = now;
    }

}
