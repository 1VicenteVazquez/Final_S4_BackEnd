package com.LUNA.habitaciones.controller;

import com.LUNA.commons.controller.CrudController;
import com.LUNA.commons.dto.habitaciones.HabitacionRequest;
import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.habitaciones.service.HabitacionService;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/habitaciones")
@Validated
public class HabitacionController extends CrudController<
        HabitacionRequest,
        HabitacionResponse,
        HabitacionService
        > {

    public HabitacionController(HabitacionService service) {
        super(service);
    }

    @GetMapping("/id-habitacion/{id}")
    public ResponseEntity<HabitacionResponse> obtenerHabitacionPorIdSinEstado(
            @PathVariable
            @Positive(message = "El ID de habitación debe ser positivo")
            Long id
    ) {
        return ResponseEntity.ok(
                service.obtenerHabitacionPorIdSinEstado(id));
    }

    @PatchMapping("/{id}/estado/{idEstado}")
    public ResponseEntity<Void> cambiarEstadoManualmente(
            @PathVariable
            @Positive(message = "El ID de habitación debe ser positivo")
            Long id,
            @PathVariable Integer idEstado
    ) {
        service.cambiarEstadoManualmente(id, idEstado);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/id-habitacion/{id}/estado-reserva/{idEstado}")
    public ResponseEntity<Void> cambiarEstadoPorReserva(
            @PathVariable
            @Positive(message = "El ID de habitación debe ser positivo")
            Long id,
            @PathVariable Integer idEstado
    ) {
        EstadoHabitacion nuevoEstado =
                EstadoHabitacion.obtenerPorId(idEstado);

        service.cambiarEstadoPorReserva(id, nuevoEstado);
        return ResponseEntity.noContent().build();
    }
}
