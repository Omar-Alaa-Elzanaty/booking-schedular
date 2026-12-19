package com.bookingscheduler.booking_scheduler.repository;

import com.bookingscheduler.booking_scheduler.dto.BookingSummaryDto;
import com.bookingscheduler.booking_scheduler.enums.SessionStatus;
import com.bookingscheduler.booking_scheduler.model.Session;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository extends JpaRepository<Session, UUID> {
    List<Session> findByStatusAndStartTimeAfterOrderByStartTimeAsc(SessionStatus status, Instant after);

    List<Session> findByHostId(UUID hostId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Session s WHERE s.id = :id")
    Optional<Session> findByIdForUpdate(@Param("id") UUID id);

    List<Session> findByStatus(SessionStatus status);

    List<Session> findByStatusAndEndTimeBefore(SessionStatus status, Instant cutoff);

    @Query("""
                Select s FROM Session s
                where s.confirmedCount < s.totalCapacity AND s.status = com.bookingscheduler.booking_scheduler.enums.SessionStatus.PUBLISHED AND
                s.startTime >= :startTime AND s.startTime < :endTime
            """)
    List<Session> findAvailableSessions(@Param("startTime") Instant startTime, @Param("endTime") Instant endTime);

    @Query("""
            SELECT s FROM Session s
                        WHERE s.host.id=:hostId AND s.status=:status and s.startTime > :now
                                    ORDER BY s.startTime ASC
            """)
    Page<Session> getUpcomingSessions(
            @Param("hostId") UUID hostId,
            @Param("status") SessionStatus status,
            @Param("now") Instant now,
            Pageable pageable);

    Page<Session> findByHostIdAndStatusAndStartTimeGreaterThanOrderByStartTimeAsc(
            UUID hostId,
            SessionStatus status,
            Instant now,
            Pageable pageable);
}
