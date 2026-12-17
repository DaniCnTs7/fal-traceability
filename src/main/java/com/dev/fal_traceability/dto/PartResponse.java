package com.dev.fal_traceability.dto;

import java.time.Instant;

import com.dev.fal_traceability.domain.Part;
import com.dev.fal_traceability.domain.Station;

public record PartResponse(
    Long id,
    String serialNumber,
    String partType,
    Station installedAtStation,
    Instant installedAt) {
  public static PartResponse from(Part part) {
    return new PartResponse(
        part.getId(),
        part.getSerialNumber(),
        part.getPartType(),
        part.getInstalledAtStation(),
        part.getInstalledAt());
  }

}
