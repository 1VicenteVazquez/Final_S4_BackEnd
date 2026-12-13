package com.LUNA.commons.dto.huespedes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.Locale;

@Schema(description = "Datos necesarios para registrar o actualizar un huésped")
public record HuespedRequest(

        @Schema(description = "Nombre del huésped", example = "Salvador")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del huésped", example = "Ramírez")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 2, max = 50, message = "El apellido paterno debe tener entre 2 y 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del huésped", example = "García")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 2, max = 50, message = "El apellido materno debe tener entre 2 y 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Correo electrónico del huésped",
                example = "salvador.ramirez@example.com")
        @NotBlank(message = "El email es requerido")
        @Size(min = 1, max = 254, message = "El email debe tener entre 1 y 254 caracteres")
        @Email(message = "El email debe tener el formato correcto (correo@dominio)")
        String email,

        @Schema(description = "Número telefónico del huésped. Debe contener exactamente 10 dígitos.",
                example = "4271234567", pattern = "^[0-9]{10}$")
        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe contener solo 10 dígitos numéricos")
        String telefono,

        @Schema(description = "Identificador del tipo de documento: 1 = INE, 2 = LICENCIA, 3 = PASAPORTE",
                example = "1", minimum = "1", maximum = "3")
        @NotNull(message = "El id del tipo de documento es requerido")
        @Min(value = 1, message = "El id del tipo de documento no es válido")
        @Max(value = 3, message = "El id del tipo de documento no es válido")
        Long idTipoDocumento,

        @Schema(description = "Número del documento de identificación del huésped",
                example = "ABC123456789", minLength = 8, maxLength = 20)
        @NotBlank(message = "El número de documento es requerido")
        @Size(min = 8, max = 20, message = "El número de documento debe tener entre 8 y 20 caracteres")
        String numeroDocumento,

        @Schema(description = "Nacionalidad del huésped", example = "Mexicana")
        @NotBlank(message = "La nacionalidad es requerida")
        @Size(min = 1, max = 100, message = "La nacionalidad debe tener entre 1 y 100 caracteres")
        String nacionalidad

) {

    public HuespedRequest {
        nombre = nombre == null ? null : nombre.trim();
        apellidoPaterno = apellidoPaterno == null ? null : apellidoPaterno.trim();
        apellidoMaterno = apellidoMaterno == null ? null : apellidoMaterno.trim();
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
        telefono = telefono == null ? null : telefono.trim();
        numeroDocumento = numeroDocumento == null ? null : numeroDocumento.trim();
        nacionalidad = nacionalidad == null ? null : nacionalidad.trim();
    }
}
