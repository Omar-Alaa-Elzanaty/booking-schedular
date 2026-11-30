package com.bookingscheduler.booking_scheduler.controller;

import com.bookingscheduler.booking_scheduler.dto.CreateSessionRequest;
import com.bookingscheduler.booking_scheduler.dto.SessionResponse;
import com.bookingscheduler.booking_scheduler.service.SessionService;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {
    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    public ResponseEntity<SessionResponse> createSession(@Valid @RequestBody CreateSessionRequest createSessionRequest) {
        SessionResponse createdSession = sessionService.createSession(createSessionRequest);
        return ResponseEntity
                .created(URI.create("/api/v1/sessions/" + createdSession.id()))
                .body(createdSession);
    }

    @PatchMapping("/{sessionId}/publish")
    public ResponseEntity<SessionResponse> publishSession(@PathVariable UUID sessionId) {
        SessionResponse publishedSession = sessionService.publishSession(sessionId);
        return ResponseEntity.ok(publishedSession);
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionResponse> getSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(sessionService.getSessionById(sessionId));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<SessionResponse>> listUpcomingPublishedSessions(){
        return ResponseEntity.ok(sessionService.listUpComingPublishedSessions());
    }

    @PatchMapping("/{sessionId}/cancel")
    public ResponseEntity<SessionResponse> cancelSession(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(sessionService.cancelSession(sessionId));
    }
}