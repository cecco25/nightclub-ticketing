package com.ceccopause.nightclub.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ceccopause.nightclub.domain.PurchaseStatus;

public record PurchaseResponse(
                Long id,
                PurchaseStatus status,
                LocalDateTime paymentDate,
                BigDecimal totalAmount,
                Integer quantity,
                String currency,
                Boolean verified,
                Long userId,
                String userEmail,
                Long ticketId,
                String eventName,
                String ticketTypeName,
                LocalDateTime validatedAt,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {
}
