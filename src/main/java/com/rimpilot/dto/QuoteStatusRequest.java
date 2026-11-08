package com.rimpilot.dto;
import jakarta.validation.constraints.NotBlank;
public record QuoteStatusRequest(@NotBlank String status) {}
