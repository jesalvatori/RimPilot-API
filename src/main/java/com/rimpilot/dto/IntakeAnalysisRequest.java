package com.rimpilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The LLM's interpretation is untrusted. This DTO deliberately excludes prices.
 * All optional fields may be null when the customer's message is incomplete.
 */
public record IntakeAnalysisRequest(
        @NotBlank @Size(max = 10000) String customerMessage,
        @Size(max = 100) String vehicleBrand,
        @Size(max = 100) String vehicleModel,
        Integer vehicleYear,
        Integer diameterInches,
        @Size(max = 100) String wheelConstruction,
        @Size(max = 100) String finish,
        Integer quantity,
        @Size(max = 120) String wheelModel,
        @Size(max = 250) String stylePreference
) { }
