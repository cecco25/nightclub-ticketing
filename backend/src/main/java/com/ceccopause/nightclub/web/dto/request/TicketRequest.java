package com.ceccopause.nightclub.web.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TicketRequest(
        @Positive @NotNull BigDecimal price,
        @Positive @NotNull Integer availableQuantity,
        LocalDateTime startSaleDate,
        @NotNull LocalDateTime endSaleDate,
        @NotNull Long eventId,
        @NotNull Long ticketTypeId) {
}
