package com.LUNA.auth.dto;

import com.LUNA.commons.enums.EstadoRegistro;
import java.util.Set;

public record UsuarioResponse(
        Long id,
        String username,
        Set<String> roles,
        EstadoRegistro estadoRegistro
) {}
