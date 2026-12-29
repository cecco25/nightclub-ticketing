package com.ceccopause.nightclub.messaging.event;

import java.time.LocalDateTime;

public record TicketValidatedEvent(
        Long purchaseId,
        Long userId,
        String eventName,
        LocalDateTime validatedAt) {
}
