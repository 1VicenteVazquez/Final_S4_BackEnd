package com.LUNA.reserva.client;

import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "HABITACIONES")
public interface HabitacionClient {

    @GetMapping("/api/habitaciones/id-habitacion/{id}")
    HabitacionResponse obtenerPorIdSinEstado(@PathVariable("id") Long id);

    @PatchMapping("/api/habitaciones/id-habitacion/{id}/restaurar-ocupacion/{idEstadoEsperado}")
    void restaurarOcupacion(
            @PathVariable("id") Long id,
            @PathVariable("idEstadoEsperado") Integer idEstadoEsperado
    );

    @PatchMapping(
            "/api/habitaciones/id-habitacion/{id}/estado-reserva/{idEstado}"
    )
    void cambiarEstadoPorReserva(
            @PathVariable("id") Long id,
            @PathVariable("idEstado") Integer idEstado
    );
}
