package com.dev.fal_traceability.dto;

import jakarta.validation.constraints.NotBlank;

public record AdvanceStationRequest(
    @NotBlank String partSerialNumber,
    @NotBlank String partType) {
}
