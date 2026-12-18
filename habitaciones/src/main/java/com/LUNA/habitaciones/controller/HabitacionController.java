package com.LUNA.habitaciones.controller;

import com.LUNA.commons.controller.CrudController;
import com.LUNA.commons.dto.habitaciones.HabitacionRequest;
import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.habitaciones.service.HabitacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Habitaciones", description = "Consulta y administra habitaciones y sus estados")
public class HabitacionController extends CrudController<
        HabitacionRequest,
        HabitacionResponse,
        HabitacionService
        > {

    public HabitacionController(HabitacionService service) {
        super(service);
    }

    @GetMapping("/id-habitacion/{id}")
    @Operation(
            summary = "Obtener habitación interna por ID",
            description = "Consulta interna para Reserva. Devuelve la habitación sin filtrar por estadoRegistro, incluso si está ELIMINADA."
    )
    public ResponseEntity<HabitacionResponse> obtenerHabitacionPorIdSinEstado(
            @PathVariable
            @Positive(message = "El ID de habitación debe ser positivo")
            Long id
    ) {
        return ResponseEntity.ok(
                service.obtenerHabitacionPorIdSinEstado(id));
    }

    @PatchMapping("/{id}/estado/{idEstado}")
    @Operation(
            summary = "Cambiar manualmente el estado de una habitación",
            description = "Cambio administrativo según la matriz contractual entre DISPONIBLE, LIMPIEZA y MANTENIMIENTO. No permite cambiar manualmente a OCUPADA, repetir el estado ni modificar una habitación OCUPADA."
    )
    public ResponseEntity<Void> cambiarEstadoManualmente(
            @PathVariable
            @Positive(message = "El ID de habitación debe ser positivo")
            Long id,
            @PathVariable Integer idEstado
    ) {
        service.cambiarEstadoManualmente(id, idEstado);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/id-habitacion/{id}/restaurar-ocupacion/{idEstadoEsperado}")
    public ResponseEntity<Void> restaurarOcupacion(
            @PathVariable @Positive Long id,
            @PathVariable Integer idEstadoEsperado
    ) {
        service.restaurarOcupacion(id, idEstadoEsperado);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/id-habitacion/{id}/estado-reserva/{idEstado}")
    @Operation(
            summary = "Cambiar automáticamente el estado por una reserva",
            description = "Endpoint interno usado por Reserva para ocupar, liberar o enviar a LIMPIEZA una habitación durante los flujos de creación, cancelación y check-out."
    )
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
