package com.LUNA.Huespedes.controller;

import com.LUNA.Huespedes.service.HuespedService;
import com.LUNA.commons.controller.CrudController;
import com.LUNA.commons.dto.huespedes.HuespedRequest;
import com.LUNA.commons.dto.huespedes.HuespedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/huespedes")
@Tag(name = "Huéspedes", description = "Operaciones para la gestión de huéspedes")
public class HuespedController extends
        CrudController<HuespedRequest, HuespedResponse, HuespedService> {

    public HuespedController(HuespedService service) {
        super(service);
    }

    @GetMapping("/id-huesped/{id}")
    @Operation(summary = "Obtener huésped por ID sin importar su estado de registro")
    @ApiResponse(responseCode = "200", description = "Huésped encontrado")
    @ApiResponse(responseCode = "400", description = "Identificador no válido")
    @ApiResponse(responseCode = "404", description = "Huésped no encontrado")
    public ResponseEntity<HuespedResponse> obtenerHuespedPorIdSinEstado(
            @PathVariable
            @Positive(message = "El id del huésped debe ser positivo")
            Long id) {

        return ResponseEntity.ok(
                service.obtenerHuespedPorIdSinEstado(id));
    }
}