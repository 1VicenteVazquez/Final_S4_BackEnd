package com.LUNA.commons.dto.recervas;

import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.dto.huespedes.HuespedResponse;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.EstadoReserva;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Datos de respuesta de una reserva")
public record ReservaResponse(
        @Schema(description = "Identificador de la reserva", example = "1")
        Long id,

        @Schema(description = "Huésped asociado")
        HuespedResponse huesped,

        @Schema(description = "Habitación asociada")
        HabitacionResponse habitacion,

        @Schema(description = "Fecha de entrada", type = "string", format = "date", example = "2026-12-20")
        LocalDate fechaEntrada,

        @Schema(description = "Fecha de salida", type = "string", format = "date", example = "2026-12-23")
        LocalDate fechaSalida,

        @Schema(description = "Número de personas", example = "2")
        Integer numeroPersonas,

        @Schema(description = "Precio por noche guardado al crear", example = "1500.00")
        BigDecimal precioNoche,

        @Schema(description = "Precio total calculado", example = "4500.00")
        BigDecimal precioTotal,

        @Schema(description = "Estado de la reserva", example = "CONFIRMADA")
        EstadoReserva estado,

        @Schema(description = "Estado del registro", example = "ACTIVO")
        EstadoRegistro estadoRegistro
) {
}
