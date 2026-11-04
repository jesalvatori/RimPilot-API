package com.rimpilot.dto;

import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record LeadReviewRequest(
    String status,
    @Size(max=2000) String internalNote,
    BigDecimal draftPrice,
    String draftCurrency
) {}
