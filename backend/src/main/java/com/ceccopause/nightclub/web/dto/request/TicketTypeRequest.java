package com.ceccopause.nightclub.web.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TicketTypeRequest(
        @NotBlank String name) {
}
