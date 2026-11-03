
package com.rimpilot.dto;

import jakarta.validation.constraints.NotBlank;

public record QuoteRequest(
    @NotBlank String customerMessage
) {
}
