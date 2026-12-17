package com.dev.fal_traceability.dto;

import com.dev.fal_traceability.domain.NonConformity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateNonConformityRequest(@NotBlank String description, @NotNull NonConformity.Severity severity) {

}
