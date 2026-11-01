
package com.quoteflow.dto;

import jakarta.validation.constraints.NotBlank;

public record QuoteRequest(
    @NotBlank String customerMessage
) {
}
