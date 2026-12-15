package com.LUNA.habitaciones.mapper;

import com.LUNA.commons.dto.habitaciones.HabitacionRequest;
import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.mapper.CommonMapper;
import com.LUNA.habitaciones.entity.Habitacion;
import org.springframework.stereotype.Component;

@Component
public class HabitacionMapper
        implements CommonMapper<HabitacionRequest, HabitacionResponse, Habitacion> {

    @Override
    public Habitacion requestAEntidad(HabitacionRequest request) {
        if (request == null) {
            return null;
        }

        return Habitacion.crear(
                request.numero(),
                request.tipo(),
                request.precio(),
                request.capacidad()
        );
    }

    @Override
    public HabitacionResponse entidadAResponse(Habitacion entidad) {
        if (entidad == null) {
            return null;
        }

        return new HabitacionResponse(
                entidad.getId(),
                entidad.getNumero(),
                entidad.getTipo(),
                entidad.getPrecio(),
                entidad.getCapacidad(),
                entidad.getEstado(),
                entidad.getEstadoRegistro()
        );
    }
}