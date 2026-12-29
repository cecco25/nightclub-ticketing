package com.ceccopause.nightclub.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(@NotNull Long ticketId) {
}
