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
        Long id,
        HuespedResponse huesped,
        HabitacionResponse habitacion,
        LocalDate fechaEntrada,
        LocalDate fechaSalida,
        Integer numeroPersonas,
        BigDecimal precioNoche,
        BigDecimal precioTotal,
        EstadoReserva estado,
        EstadoRegistro estadoRegistro
) {
}
