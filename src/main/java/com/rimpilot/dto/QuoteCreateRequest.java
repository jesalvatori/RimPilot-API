package com.rimpilot.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record QuoteCreateRequest(
 @NotNull Long leadId,
 @NotBlank @Size(max=250) String wheelDescription,
 @Size(max=1000) @Pattern(regexp="https://.+") String wheelProductUrl,
 @Size(max=1000) @Pattern(regexp="https://.+") String wheelImageUrl,
 @NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal amount,
 @NotBlank @Pattern(regexp="[A-Z]{3}") String currency,
 @Size(max=2000) String notes,
 LocalDate validUntil
) {}
