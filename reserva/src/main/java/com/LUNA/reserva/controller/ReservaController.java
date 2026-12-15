package com.LUNA.reserva.controller;

import com.LUNA.commons.dto.reservas.ReservaRequest;
import com.LUNA.commons.dto.reservas.ReservaActualizarRequest;
import com.LUNA.commons.dto.reservas.ReservaResponse;
import com.LUNA.commons.dto.reservas.ReservasPorEstadoResponse;
import com.LUNA.reserva.service.ReservaService;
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
public class ReservaController {

    private final ReservaService reservaService;

    @PostMapping
    public ResponseEntity<ReservaResponse> registrar(
            @Valid @RequestBody ReservaRequest request
    ) {
        ReservaResponse respuesta = reservaService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listar() {
        return ResponseEntity.ok(reservaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> obtenerPorId(
            @PathVariable
            @Positive(message = "El ID de la reserva debe ser positivo")
            Long id
    ) {
        return ResponseEntity.ok(reservaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponse> actualizar(
            @PathVariable
            @Positive(message = "El ID de la reserva debe ser positivo")
            Long id,
            @Valid @RequestBody ReservaActualizarRequest request
    ) {
        return ResponseEntity.ok(reservaService.actualizar(id, request));
    }

    @PatchMapping("/{idReserva}/estado/{idEstado}")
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
    public ResponseEntity<Void> eliminar(
            @PathVariable
            @Positive(message = "El ID de la reserva debe ser positivo")
            Long id
    ) {
        reservaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/huesped/{idHuesped}/vigentes")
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
    public ResponseEntity<List<ReservaResponse>> obtenerHistorico() {
        return ResponseEntity.ok(reservaService.obtenerHistorico());
    }

    @GetMapping("/reportes/por-estado")
    public ResponseEntity<ReservasPorEstadoResponse> obtenerReservasPorEstado() {
        return ResponseEntity.ok(reservaService.obtenerReservasPorEstado());
    }
}
