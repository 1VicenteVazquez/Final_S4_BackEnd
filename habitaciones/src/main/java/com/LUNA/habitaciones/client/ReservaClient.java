package com.LUNA.habitaciones.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "reserva")
public interface ReservaClient {

    @GetMapping(
            "/api/reservas/habitacion/{idHabitacion}/numero-personas-vigente"
    )
    Integer obtenerNumeroPersonasVigente(
            @PathVariable("idHabitacion") Long idHabitacion
    );
}
