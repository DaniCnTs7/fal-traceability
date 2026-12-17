package com.dev.fal_traceability.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateWorkOrderRequest(@NotBlank String serialNumber, @NotBlank String model) {
}
