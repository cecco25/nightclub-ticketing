package com.ceccopause.nightclub.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
                @NotBlank @Size(min = 2) String name,
                @NotBlank @Size(min = 2) String surname,
                @NotBlank @Size(min = 2) String username,
                @Email @NotBlank String email,
                @Size(min = 8) String password) {
}
