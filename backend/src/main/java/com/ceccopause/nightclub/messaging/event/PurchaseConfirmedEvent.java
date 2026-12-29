package com.ceccopause.nightclub.messaging.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Message payload when a purchase is confirmed
public record PurchaseConfirmedEvent(
        Long purchaseId,
        Long userId,
        String userEmail,
        String eventName,
        BigDecimal totalAmount,
        String currency,
        LocalDateTime confirmedAt) {
}
