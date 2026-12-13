package com.LUNA.commons.dto.habitaciones;

import com.LUNA.commons.enums.TipoHabitacion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Datos para registrar o actualizar una habitación")
public record HabitacionRequest(

        @Schema(description = "Número de habitación", example = "101")
        @NotNull(message = "El número de habitación es requerido")
        @Positive(message = "El número de habitación debe ser positivo")
        Integer numero,

        @Schema(description = "Tipo de habitación", example = "DOBLE")
        @NotNull(message = "El tipo de habitación es requerido")
        TipoHabitacion tipo,

        @Schema(description = "Precio por noche", example = "1500.00")
        @NotNull(message = "El precio es requerido")
        @DecimalMin(value = "0.00", inclusive = false, message = "El precio debe ser mayor que cero")
        @Digits(integer = 10, fraction = 2, message = "El precio admite hasta 10 enteros y 2 decimales")
        BigDecimal precio,

        @Schema(description = "Capacidad máxima", example = "2")
        @NotNull(message = "La capacidad es requerida")
        @Positive(message = "La capacidad debe ser al menos 1")
        Integer capacidad
) {
}