package com.rimpilot.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record LeadContactRequest(
    @Size(max=160) String customerName,
    @Email @Size(max=254) String customerEmail,
    @Size(max=50) String customerPhone
) {}
