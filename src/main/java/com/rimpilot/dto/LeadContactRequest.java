package com.rimpilot.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record LeadContactRequest(
    @Size(max=160) String customerName,
    @Email @Size(max=254) String customerEmail,
    @Size(max=50) @Pattern(regexp="\\+[1-9][0-9]{5,14}", message="Use an international phone number, such as +15551234567") String customerPhone
) {}
