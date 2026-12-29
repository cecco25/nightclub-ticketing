package com.ceccopause.nightclub.web.dto.response;

import java.time.LocalDateTime;

import com.ceccopause.nightclub.domain.Role;

public record UserResponse(
                Long id,
                String name,
                String surname,
                String username,
                String email,
                Role role,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {
}
