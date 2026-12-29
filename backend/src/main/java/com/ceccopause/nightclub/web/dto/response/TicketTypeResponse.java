package com.ceccopause.nightclub.web.dto.response;

import java.time.LocalDateTime;

public record TicketTypeResponse(
        Long id,
        String name,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
