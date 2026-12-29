package com.ceccopause.nightclub.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketResponse(
        Long id,
        BigDecimal price,
        Integer availableQuantity,
        LocalDateTime startSaleDate,
        LocalDateTime endSaleDate,
        Long eventId,
        String eventName,
        Long ticketTypeId,
        String ticketTypeName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
