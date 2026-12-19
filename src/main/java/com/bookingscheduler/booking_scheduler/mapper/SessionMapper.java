package com.bookingscheduler.booking_scheduler.mapper;

import com.bookingscheduler.booking_scheduler.dto.CreateSessionRequest;
import com.bookingscheduler.booking_scheduler.dto.SessionResponse;
import com.bookingscheduler.booking_scheduler.model.Session;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SessionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "confirmedCount", constant = "0")
    @Mapping(target = "status", expression = "java(com.bookingscheduler.booking_scheduler.enums.SessionStatus.DRAFT)")
    Session toEntity(CreateSessionRequest request);

    SessionResponse toResponse(Session session);

    List<SessionResponse> toResponseList(List<Session> sessions);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "confirmedCount", ignore = true)
    void updateEntityFromRequest(CreateSessionRequest request, @MappingTarget Session session);
}
