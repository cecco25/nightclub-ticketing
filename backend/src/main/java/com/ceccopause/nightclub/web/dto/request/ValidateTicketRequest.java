package com.ceccopause.nightclub.web.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ValidateTicketRequest(@NotBlank String code) {
}
