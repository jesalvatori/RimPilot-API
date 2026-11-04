package com.rimpilot.dto;

public record WheelMatchResponse(
    Long configurationId,
    Long productId,
    Long supplierId,
    int diameterInches,
    String construction,
    String finish,
    String pricingStatus
) {}
