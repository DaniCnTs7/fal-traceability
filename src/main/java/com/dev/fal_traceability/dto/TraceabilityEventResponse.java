package com.dev.fal_traceability.dto;

import java.time.Instant;

import com.dev.fal_traceability.domain.Station;
import com.dev.fal_traceability.domain.TraceabilityEvent;

public record TraceabilityEventResponse(
    Long id,
    TraceabilityEvent.EventType eventType,
    Station station,
    String username,
    String details,
    Instant occurredAt) {
  public static TraceabilityEventResponse from(TraceabilityEvent event) {
    return new TraceabilityEventResponse(
        event.getId(),
        event.getEventType(),
        event.getStation(),
        event.getUsername(),
        event.getDetails(),
        event.getOccurredAt());
  }
}
