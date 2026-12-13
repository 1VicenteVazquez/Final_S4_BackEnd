package com.LUNA.commons.dto.habitaciones;


import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.TipoHabitacion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de respuesta de una habitación")
public record HabitacionResponse(
        @Schema(description = "Identificador de la habitación", example = "1")
        Long id,

        @Schema(description = "Número de habitación", example = "101")
        Integer numero,

        @Schema(description = "Tipo", example = "DOBLE")
        TipoHabitacion tipo,

        @Schema(description = "Precio por noche", example = "1500.00")
        BigDecimal precio,

        @Schema(description = "Capacidad", example = "2")
        Integer capacidad,

        @Schema(description = "Estado de la habitación", example = "DISPONIBLE")
        EstadoHabitacion estado,

        @Schema(description = "Estado del registro", example = "ACTIVO")
        EstadoRegistro estadoRegistro
) {
}

