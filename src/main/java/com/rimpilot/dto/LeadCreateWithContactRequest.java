package com.rimpilot.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Optional customer identification alongside a reviewed AI intake. */
public record LeadCreateWithContactRequest(
    @NotNull @Valid IntakeAnalysisRequest intake,
    @Size(max=160) String customerName,
    @Email @Size(max=254) String customerEmail,
    @Size(max=50) String customerPhone
) {}
