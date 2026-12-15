package com.LUNA.reserva.service;

import com.LUNA.commons.dto.reservas.ReservaActualizarRequest;
import com.LUNA.commons.dto.reservas.ReservaRequest;
import com.LUNA.commons.dto.reservas.ReservaResponse;
import com.LUNA.commons.dto.reservas.ReservasPorEstadoResponse;

import java.util.List;

public interface ReservaService {

    List<ReservaResponse> listar();

    ReservaResponse obtenerPorId(Long id);

    ReservaResponse registrar(ReservaRequest request);

    ReservaResponse actualizar(Long id, ReservaActualizarRequest request);

    ReservaResponse cambiarEstado(Long idReserva, Integer idEstado);

    void eliminar(Long id);

    boolean tieneReservasVigentes(Long idHuesped);

    Integer obtenerNumeroPersonasVigentePorHabitacion(Long idHabitacion);

    List<ReservaResponse> obtenerHistorico();

    ReservasPorEstadoResponse obtenerReservasPorEstado();
}
