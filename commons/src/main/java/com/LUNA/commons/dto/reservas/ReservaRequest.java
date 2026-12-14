package com.LUNA.commons.dto.reservas;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

@Schema(description = "Datos para crear una reserva")
public record ReservaRequest(

        @Schema(description = "Identificador del huésped", example = "1")
        @NotNull(message = "El ID del huésped es requerido")
        @Positive(message = "El ID del huésped debe ser positivo")
        Long idHuesped,

        @Schema(description = "Identificador de la habitación", example = "101")
        @NotNull(message = "El ID de la habitación es requerido")
        @Positive(message = "El ID de la habitación debe ser positivo")
        Long idHabitacion,

        @Schema(description = "Fecha de entrada", type = "string", format = "date", example = "2026-12-20")
        @NotNull(message = "La fecha de entrada es requerida")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate fechaEntrada,

        @Schema(description = "Fecha de salida", type = "string", format = "date", example = "2026-12-23")
        @NotNull(message = "La fecha de salida es requerida")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate fechaSalida,

        @Schema(description = "Número de personas", example = "2")
        @NotNull(message = "El número de personas es requerido")
        @Positive(message = "El número de personas debe ser al menos 1")
        Integer numeroPersonas
) {
}
