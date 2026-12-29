package com.ceccopause.nightclub.web.dto.response;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String name,
        LocalDateTime date,
        String description,
        String imageUrl,
        LocalDateTime publicationDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
