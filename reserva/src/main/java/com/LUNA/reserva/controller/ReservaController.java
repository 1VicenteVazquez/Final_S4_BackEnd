package com.LUNA.reserva.controller;

import com.LUNA.commons.dto.reservas.ReservaRequest;
import com.LUNA.commons.dto.reservas.ReservaActualizarRequest;
import com.LUNA.commons.dto.reservas.ReservaResponse;
import com.LUNA.commons.dto.reservas.ReservasPorEstadoResponse;
import com.LUNA.reserva.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
@Validated
@Tag(name = "Reservas", description = "Gestiona reservas y coordina sus cambios de estado con Habitaciones")
public class ReservaController {

    private final ReservaService reservaService;

    @PostMapping
    @Operation(
            summary = "Crear una reserva",
            description = "Valida al huésped activo y la habitación activa DISPONIBLE, comprueba capacidad y reserva vigente, cambia la habitación a OCUPADA y calcula los precios en el backend."
    )
    public ResponseEntity<ReservaResponse> registrar(
            @Valid @RequestBody ReservaRequest request
    ) {
        ReservaResponse respuesta = reservaService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping
    @Operation(
            summary = "Listar reservas activas",
            description = "Devuelve las reservas no eliminadas lógicamente, incluyendo los datos relacionados de huésped y habitación."
    )
    public ResponseEntity<List<ReservaResponse>> listar() {
        return ResponseEntity.ok(reservaService.listar());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consultar una reserva activa",
            description = "Obtiene una reserva por ID con los datos de huésped y habitación. Las reservas eliminadas responden 404."
    )
    public ResponseEntity<ReservaResponse> obtenerPorId(
            @PathVariable
            @Positive(message = "El ID de la reserva debe ser positivo")
            Long id
    ) {
        return ResponseEntity.ok(reservaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Modificar las fechas de una reserva",
            description = "Solo modifica fechas y recalcula precioTotal. CONFIRMADA permite cambiar entrada y salida; EN_CURSO solo salida; FINALIZADA y CANCELADA no se modifican. Huésped y habitación son inmutables."
    )
    public ResponseEntity<ReservaResponse> actualizar(
            @PathVariable
            @Positive(message = "El ID de la reserva debe ser positivo")
            Long id,
            @Valid @RequestBody ReservaActualizarRequest request
    ) {
        return ResponseEntity.ok(reservaService.actualizar(id, request));
    }

    @PatchMapping("/{idReserva}/estado/{idEstado}")
    @Operation(
            summary = "Cambiar el estado de una reserva",
            description = "Permite CONFIRMADA→EN_CURSO (check-in), EN_CURSO→FINALIZADA (check-out) y CONFIRMADA→CANCELADA. Coordina los cambios de Habitaciones requeridos por cada flujo."
    )
    public ResponseEntity<ReservaResponse> cambiarEstado(
            @PathVariable
            @Positive(message = "El ID de la reserva debe ser positivo")
            Long idReserva,
            @PathVariable Integer idEstado
    ) {
        return ResponseEntity.ok(
                reservaService.cambiarEstado(idReserva, idEstado));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar lógicamente una reserva",
            description = "Solo permite eliminar reservas FINALIZADA o CANCELADA. No cambia la habitación y la reserva permanece en los reportes históricos."
    )
    public ResponseEntity<Void> eliminar(
            @PathVariable
            @Positive(message = "El ID de la reserva debe ser positivo")
            Long id
    ) {
        reservaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/huesped/{idHuesped}/vigentes")
    @Operation(
            summary = "Consultar reservas vigentes de un huésped",
            description = "Consulta interna para Huéspedes. Indica si el huésped tiene reservas CONFIRMADA o EN_CURSO."
    )
    public ResponseEntity<Boolean> tieneReservasVigentes(
            @PathVariable
            @Positive(message = "El ID del huésped debe ser positivo")
            Long idHuesped
    ) {
        return ResponseEntity.ok(
                reservaService.tieneReservasVigentes(idHuesped));
    }

    @GetMapping(
            "/habitacion/{idHabitacion}/numero-personas-vigente"
    )
    @Operation(
            summary = "Consultar personas de la reserva vigente de una habitación",
            description = "Consulta interna para Habitaciones. Devuelve el número de personas de la reserva CONFIRMADA o EN_CURSO, o 0 si no hay una reserva vigente."
    )
    public ResponseEntity<Integer> obtenerNumeroPersonasVigentePorHabitacion(
            @PathVariable
            @Positive(message = "El ID de la habitación debe ser positivo")
            Long idHabitacion
    ) {
        return ResponseEntity.ok(
                reservaService.obtenerNumeroPersonasVigentePorHabitacion(
                        idHabitacion
                )
        );
    }

    @GetMapping("/reportes/historico")
    @Operation(
            summary = "Consultar el histórico de reservas",
            description = "Reporte administrativo con todas las reservas, incluidas CANCELADAS y eliminadas lógicamente."
    )
    public ResponseEntity<List<ReservaResponse>> obtenerHistorico() {
        return ResponseEntity.ok(reservaService.obtenerHistorico());
    }

    @GetMapping("/reportes/por-estado")
    @Operation(
            summary = "Agrupar reservas por estado",
            description = "Reporte administrativo que agrupa todas las reservas por EstadoReserva e incluye las eliminadas lógicamente."
    )
    public ResponseEntity<ReservasPorEstadoResponse> obtenerReservasPorEstado() {
        return ResponseEntity.ok(reservaService.obtenerReservasPorEstado());
    }
}
