package com.LUNA.commons.dto.huespedes;

import com.LUNA.commons.enums.EstadoRegistro;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un huésped")
public record HuespedResponse(

        @Schema(description = "Identificador único del huésped", example = "1")
        Long id,

        @Schema(description = "Nombre completo del huésped",
                example = "Salvador Ramírez Hernández")
        String nombre,

        @Schema(description = "Correo electrónico del huésped",
                example = "salvador.ramirez@example.com")
        String email,

        @Schema(description = "Número telefónico de contacto del huésped",
                example = "4271234567")
        String telefono,

        @Schema(description = "Descripción del tipo de documento del huésped",
                example = "INE")
        String tipoDocumento,

        @Schema(description = "Identificador del tipo de documento asociado al huésped",
                example = "1")
        Long idTipoDocumento,

        @Schema(description = "Número del documento de identificación del huésped",
                example = "ABC123456789")
        String numeroDocumento,

        @Schema(description = "Nacionalidad del huésped", example = "Mexicana")
        String nacionalidad,

        @Schema(description = "Estado del registro del huésped",
                example = "ACTIVO", allowableValues = {"ACTIVO", "ELIMINADO"})
        EstadoRegistro estadoRegistro

) {}