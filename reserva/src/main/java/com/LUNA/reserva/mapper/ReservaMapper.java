package com.LUNA.reserva.mapper;

import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.dto.huespedes.HuespedResponse;
import com.LUNA.commons.dto.reservas.ReservaRequest;
import com.LUNA.commons.dto.reservas.ReservaResponse;
import com.LUNA.reserva.entity.Reserva;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ReservaMapper {

    public Reserva requestAEntidad(
            ReservaRequest request,
            Integer capacidadHabitacion,
            BigDecimal precioNoche
    ) {
        if (request == null) {
            return null;
        }

        return Reserva.crear(
                request.idHuesped(),
                request.idHabitacion(),
                request.fechaEntrada(),
                request.fechaSalida(),
                request.numeroPersonas(),
                capacidadHabitacion,
                precioNoche
        );
    }

    public ReservaResponse entidadAResponse(
            Reserva entidad,
            HuespedResponse huesped,
            HabitacionResponse habitacion
    ) {
        if (entidad == null) {
            return null;
        }

        return new ReservaResponse(
                entidad.getId(),
                huesped,
                habitacion,
                entidad.getFechaEntrada(),
                entidad.getFechaSalida(),
                entidad.getNumeroPersonas(),
                entidad.getPrecioNoche(),
                entidad.getPrecioTotal(),
                entidad.getEstado(),
                entidad.getEstadoRegistro()
        );
    }
}