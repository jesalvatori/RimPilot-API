package com.rimpilot.dto;

import com.rimpilot.model.SalesLead;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record LeadResponse(
    Long id, String customerMessage, String customerName, String customerEmail, String customerPhone, String vehicleBrand, String vehicleModel,
    Integer vehicleYear, Integer diameterInches, String wheelConstruction,
    String finish, Integer quantity, String wheelModel, String stylePreference,
    String intakeStatus, String status, List<String> missingFields,
    String nextAction, String suggestedEnglishReply, boolean requiresHumanReview,
    String internalNote, BigDecimal draftPrice, String draftCurrency,
    LocalDateTime createdAt, LocalDateTime completedAt
) {
    public static LeadResponse of(SalesLead entity, IntakeAnalysisResult result) {
        return new LeadResponse(entity.getId(),entity.getCustomerMessage(),entity.getCustomerName(),entity.getCustomerEmail(),entity.getCustomerPhone(),
            entity.getVehicleBrand(),entity.getVehicleModel(),entity.getVehicleYear(),
            entity.getDiameterInches(),entity.getWheelConstruction(),entity.getFinish(),
            entity.getQuantity(),entity.getWheelModel(),entity.getStylePreference(),
            entity.getIntakeStatus(),entity.getStatus(),result.missingFields(),
            result.nextAction(),result.suggestedEnglishReply(),true,
            entity.getInternalNote(),entity.getDraftPrice(),entity.getDraftCurrency(),
            entity.getCreatedAt(), entity.getCompletedAt());
    }
}
