package com.LUNA.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El username es requerido")
        String username,

        @NotBlank(message = "La contraseÃ±a es requerida")
        String password
) {}