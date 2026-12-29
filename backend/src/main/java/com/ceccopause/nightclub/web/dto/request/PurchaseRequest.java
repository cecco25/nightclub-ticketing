package com.ceccopause.nightclub.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PurchaseRequest(
        @NotBlank String currency,
        @NotNull Long userId,
        @NotNull Long ticketId) {
}
