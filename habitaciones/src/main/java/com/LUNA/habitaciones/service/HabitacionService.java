package com.LUNA.habitaciones.service;

import com.LUNA.commons.dto.habitaciones.HabitacionRequest;
import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.commons.service.CrudService;

public interface HabitacionService
        extends CrudService<HabitacionRequest, HabitacionResponse> {

    HabitacionResponse obtenerHabitacionPorIdSinEstado(Long id);

    void cambiarEstadoManualmente(Long id, Integer idEstado);

    void restaurarOcupacion(Long id, Integer idEstadoEsperado);

    void cambiarEstadoPorReserva(
            Long id,
            EstadoHabitacion nuevoEstado
    );
}

