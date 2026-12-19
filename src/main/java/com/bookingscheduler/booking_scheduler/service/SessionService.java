package com.bookingscheduler.booking_scheduler.service;

import com.bookingscheduler.booking_scheduler.dto.CreateSessionRequest;
import com.bookingscheduler.booking_scheduler.dto.SessionResponse;
import com.bookingscheduler.booking_scheduler.enums.AccountStatus;
import com.bookingscheduler.booking_scheduler.enums.BookingStatus;
import com.bookingscheduler.booking_scheduler.enums.SessionStatus;
import com.bookingscheduler.booking_scheduler.exception.BusinessRuleException;
import com.bookingscheduler.booking_scheduler.exception.ResourceNotFoundException;
import com.bookingscheduler.booking_scheduler.mapper.SessionMapper;
import com.bookingscheduler.booking_scheduler.model.Booking;
import com.bookingscheduler.booking_scheduler.model.Session;
import com.bookingscheduler.booking_scheduler.model.User;
import com.bookingscheduler.booking_scheduler.repository.BookingRepository;
import com.bookingscheduler.booking_scheduler.repository.SessionRepository;
import com.bookingscheduler.booking_scheduler.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class SessionService {
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final SessionMapper sessionMapper;

    public SessionService(
            SessionRepository sessionRepository,
            UserRepository userRepository,
            BookingRepository bookingRepository,
            SessionMapper sessionMapper) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.sessionMapper = sessionMapper;
    }

    @PreAuthorize("hasAnyRole('HOST', 'ADMIN')")
    @Transactional
    public SessionResponse createSession(CreateSessionRequest request) {
        User host = userRepository.findById(request.hostId())
                .orElseThrow(() -> new ResourceNotFoundException("Host not found"));

        if (host.getStatus() != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("Host is not active");
        }

        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessRuleException("End time is not after start time");
        }

        Session session = new Session();
        session.setHost(host);
        session.setTitle(request.title().trim());
        session.setDescription(request.description() != null ? request.description().trim() : "");
        session.setStartTime(request.startTime());
        session.setEndTime(request.endTime());
        session.setTotalCapacity(request.totalCapacity());
        session.setConfirmedCount(0);
        session.setStatus(SessionStatus.DRAFT);

        session = sessionRepository.save(session);

        return sessionMapper.toResponse(session);
    }

    public SessionResponse publishSession(UUID sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        if (session.getStatus() != SessionStatus.DRAFT) {
            throw new BusinessRuleException("Session is not active");
        }

        if (!session.getEndTime().isAfter(session.getStartTime())) {
            throw new BusinessRuleException("End time is not after start time");
        }

        if (!session.getStartTime().isAfter(session.getEndTime())) {
            throw new BusinessRuleException("Start time is not after end time");
        }

        session.setStatus(SessionStatus.PUBLISHED);
        session = sessionRepository.save(session);

        return sessionMapper.toResponse(session);
    }

    @Transactional(readOnly = true)
    public SessionResponse getSessionById(UUID sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
        return sessionMapper.toResponse(session);
    }

    public List<SessionResponse> listUpComingPublishedSessions() {
        return sessionRepository
                .findByStatusAndStartTimeAfterOrderByStartTimeAsc(SessionStatus.PUBLISHED, Instant.now())
                .stream()
                .map(sessionMapper::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('HOST', 'ADMIN')")
    @Transactional
    public SessionResponse cancelSession(UUID sessionId) {
        Session session = sessionRepository.findByIdForUpdate(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found."));

        if (session.getStatus() == SessionStatus.CANCELLED) {
            return sessionMapper.toResponse(session);
        }

        if (session.getStatus() == SessionStatus.COMPLETED) {
            throw new BusinessRuleException("Session is already completed");
        }

        Instant now = Instant.now();
        session.setStatus(SessionStatus.CANCELLED);

        List<Booking> confirmedBookings = bookingRepository.findBySessionIdAndStatus(sessionId, BookingStatus.CONFIRMED);

        for (Booking booking : confirmedBookings) {
            booking.cancel(now);
        }

        session.setConfirmedCount(0);

        return sessionMapper.toResponse(session);
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> getSessions(SessionStatus status) {
        List<Session> sessions = (status == null)
                ? sessionRepository.findAll()
                : sessionRepository.findByStatus(status);

        return sessionMapper.toResponseList(sessions);
    }

    @Scheduled(fixedDelayString = "300000")
    @Transactional
    public void completeEndedSessions() {
        Instant now = Instant.now();
        var endedSessions = sessionRepository.findByStatusAndEndTimeBefore(
                SessionStatus.PUBLISHED,
                now
        );

        for (Session session : endedSessions) {
            session.setStatus(SessionStatus.COMPLETED);
        }
    }

}
