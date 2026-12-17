package com.dev.fal_traceability.dto;

import java.time.Instant;

import com.dev.fal_traceability.domain.NonConformity;
import com.dev.fal_traceability.domain.Station;

public record NonConformityResponse(
    Long id,
    Long workOrderId,
    Station station,
    String description,
    NonConformity.Severity severity,
    NonConformity.Status status,
    String reportedBy,
    Instant reportedAt,
    String resolvedBy,
    Instant resolvedAt) {
  public static NonConformityResponse from(NonConformity nonConformity) {
    return new NonConformityResponse(
        nonConformity.getId(),
        nonConformity.getWorkOrder().getId(),
        nonConformity.getStation(),
        nonConformity.getDescription(),
        nonConformity.getSeverity(),
        nonConformity.getStatus(),
        nonConformity.getReportedBy(),
        nonConformity.getReportedAt(),
        nonConformity.getResolvedBy(),
        nonConformity.getResolvedAt());
  }
}
