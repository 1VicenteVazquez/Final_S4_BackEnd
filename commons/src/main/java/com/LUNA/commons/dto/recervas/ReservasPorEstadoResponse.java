package com.LUNA.commons.dto.recervas;

import com.LUNA.commons.enums.EstadoReserva;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;

@Schema(description = "Reservas agrupadas por estado")
public record ReservasPorEstadoResponse(
        @Schema(description = "Reservas agrupadas por EstadoReserva")
        Map<EstadoReserva, List<ReservaResponse>> reservasPorEstado
) {
}