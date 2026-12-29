package com.ceccopause.nightclub.web.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EventRequest(
                @NotBlank String name,
                @NotNull LocalDateTime date,
                String description,
                String imageUrl,
                LocalDateTime publicationDate) {
}
