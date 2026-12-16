package com.LUNA.commons.controller;

import com.LUNA.commons.docs.ProblemaDoc;
import com.LUNA.commons.service.CrudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@Validated
@ApiResponse(responseCode = "400", description = "Datos o parÃ¡metros invÃ¡lidos",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDoc.class)))
@ApiResponse(responseCode = "500", description = "Error interno del servidor",
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemaDoc.class)))

public class CrudController<RQ, RS, S extends CrudService<RQ, RS>> {

    protected final S service;

    @GetMapping
    @Operation(
            summary = "Listar registros activos",
            description = "Devuelve los registros activos del recurso. Los registros eliminados lógicamente no aparecen."
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    public ResponseEntity<List<RS>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener registro activo por ID",
            description = "Devuelve el registro activo identificado. Si no existe o fue eliminado lógicamente, responde 404."
    )
    @ApiResponse(responseCode = "200", description = "Registro encontrado")
    @ApiResponse(responseCode = "404", description = "El registro no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<RS> obtenerPorId(

            @Parameter(description = "Id del registro", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id
    ) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(
            summary = "Registrar un nuevo recurso",
            description = "Crea un registro aplicando las validaciones y reglas de negocio definidas para el recurso."
    )
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "409", description = "Conflicto con los datos enviados",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<RS> registrar(
            @Valid @RequestBody RQ request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.registrar(request));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar un registro existente",
            description = "Actualiza el registro indicado aplicando las reglas de modificación propias del recurso."
    )
    @ApiResponse(responseCode = "200", description = "Registro actualizado")
    @ApiResponse(responseCode = "404", description = "El registro no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Conflicto con los nuevos datos del registro",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<RS> actualizar(

            @Parameter(description = "Id del registro", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id,

            @Valid @RequestBody RQ request
    ) {
        return ResponseEntity.ok(service.actualizar(request, id));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar un registro lógicamente",
            description = "Marca el registro como eliminado sin borrarlo físicamente. Las reglas del recurso pueden impedir la operación con 409."
    )
    @ApiResponse(responseCode = "204", description = "Registro eliminado")
    @ApiResponse(responseCode = "404", description = "El registro no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "El registro estÃ¡ en uso y no puede eliminarse",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Id del registro", example = "1")
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id
    ) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
