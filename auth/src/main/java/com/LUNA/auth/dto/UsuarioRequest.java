package com.LUNA.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UsuarioRequest(
        @NotBlank(message = "El usuario es requerido")
        @Size(min = 5, max = 20, message = "El usuario debe tener entre 5 y 20 caracteres")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "El usuario contiene caracteres no permitidos")
        String username,

        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres")
        @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*[0-9]).+$",
                message = "La contraseña debe contener al menos una letra y un número")
        String password,

        @NotEmpty(message = "Debes seleccionar un rol")
        @Size(max = 1, message = "Selecciona un único rol")
        Set<@NotBlank String> roles
) {
    public UsuarioRequest {
        username = username == null ? null : username.trim();
    }
}
