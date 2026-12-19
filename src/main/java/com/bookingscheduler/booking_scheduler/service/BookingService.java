package com.bookingscheduler.booking_scheduler.service;

import com.bookingscheduler.booking_scheduler.config.SchedulerBookingProperties;
import com.bookingscheduler.booking_scheduler.dto.BookingResponse;
import com.bookingscheduler.booking_scheduler.dto.CreateBookingRequest;
import com.bookingscheduler.booking_scheduler.enums.AccountStatus;
import com.bookingscheduler.booking_scheduler.enums.BookingStatus;
import com.bookingscheduler.booking_scheduler.enums.SessionStatus;
import com.bookingscheduler.booking_scheduler.event.BookingConfirmedEvent;
import com.bookingscheduler.booking_scheduler.exception.BusinessRuleException;
import com.bookingscheduler.booking_scheduler.exception.ResourceNotFoundException;
import com.bookingscheduler.booking_scheduler.model.Booking;
import com.bookingscheduler.booking_scheduler.model.Session;
import com.bookingscheduler.booking_scheduler.model.User;
import com.bookingscheduler.booking_scheduler.repository.BookingRepository;
import com.bookingscheduler.booking_scheduler.repository.SessionRepository;
import com.bookingscheduler.booking_scheduler.repository.UserRepository;
import com.bookingscheduler.booking_scheduler.security.CurrentUserProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.awt.print.Book;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher publisher;
    private final CurrentUserProvider currentUserProvider;
    private final SchedulerBookingProperties schedulerBookingProperties;

    public BookingService(
            BookingRepository bookingRepository,
            SessionRepository sessionRepository,
            UserRepository userRepository,
            ApplicationEventPublisher publisher,
            CurrentUserProvider currentUserProvider,
            SchedulerBookingProperties schedulerBookingProperties) {
        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.publisher = publisher;
        this.currentUserProvider = currentUserProvider;
        this.schedulerBookingProperties = schedulerBookingProperties;
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        Session session = sessionRepository.findByIdForUpdate(request.sessionId())
                .orElseThrow(() -> new ResourceAccessException("session not found"));

        User attendee = userRepository.findById(request.attendeeId())
                .orElseThrow(() -> new ResourceAccessException("attendee not found"));

        if (attendee.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("Attendee account is not active");
        }

        if (session.getStatus() != SessionStatus.PUBLISHED) {
            throw new BusinessRuleException("Session status is not published");
        }

        if (session.getConfirmedCount() >= session.getTotalCapacity()) {
            throw new BusinessRuleException("Session confirmed capacity exceeded");
        }

        boolean alreadyBooked = bookingRepository.existsBySessionIdAndAttendeeIdAndStatus(
                session.getId(),
                attendee.getId(),
                BookingStatus.CONFIRMED);

        if (alreadyBooked) {
            throw new BusinessRuleException("Booking already exists");
        }

        session.setConfirmedCount(session.getConfirmedCount() + 1);

        Booking booking = new Booking();
        booking.setSession(session);
        booking.setAttendee(attendee);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);

        publisher.publishEvent(new BookingConfirmedEvent(
                saved.getId(),
                session.getId(),
                attendee.getId(),
                Instant.now()
        ));

        return new BookingResponse(
                saved.getId(),
                session.getId(),
                attendee.getId(),
                saved.getStatus(),
                saved.getBookedAt(),
                saved.getCancelledAt()
        );
    }

    @Transactional
    public BookingResponse cancelBooking(UUID bookingId) {
        var booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceAccessException("booking not found"));

        User currentUser = currentUserProvider.getCurrentUser();
        boolean isOwner = booking.getAttendee().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new BusinessRuleException("You are not allowed to cancel another user's booking");
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return toBookingResponse(booking);
        }

        Session session = sessionRepository.findByIdForUpdate(booking.getSession().getId())
                .orElseThrow(() -> new ResourceAccessException("session not found"));

        Instant now = Instant.now();
        Instant cuttoffTime = session.getStartTime().minus(Duration.ofHours(schedulerBookingProperties.cancellationCutoffHours()));
        if (!now.isBefore(cuttoffTime)) {
            throw
                    new BusinessRuleException("Can't cancel another user's booking");
        }
        booking.cancel(now);

        int updatedCount = Math.max(0, session.getConfirmedCount() - 1);
        session.setConfirmedCount(updatedCount);

        Booking saved = bookingRepository.save(booking);
        return toBookingResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByAttendee(UUID attendeeId) {
        if (!userRepository.existsById(attendeeId)) {
            throw new ResourceAccessException("attendee not found");
        }

        return bookingRepository.findByAttendeeId(attendeeId)
                .stream()
                .map(this::toBookingResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceAccessException("booking not found"));

        return toBookingResponse(booking);
    }

    private BookingResponse toBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getSession().getId(),
                booking.getAttendee().getId(),
                booking.getStatus(),
                booking.getBookedAt(),
                booking.getCancelledAt()
        );
    }
}
