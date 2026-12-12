package com.LUNA.commons.enums;

import com.LUNA.commons.exceptions.DatoInvalidoException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
@Getter
public enum TipoDocumento {

    INE(1L, "INE"),
    LICENCIA(2L, "Licencia de conducir"),
    PASAPORTE(3L, "Pasaporte");

    private final Long id;
    private final String descripcion;

    public static TipoDocumento obtenerTipoDocumentoPorId(Long id) {

        for (TipoDocumento t : values()) {
            if (Objects.equals(t.id, id))
                return t;
        }

        throw new DatoInvalidoException("Id de tipo de documento no válido: " + id);
    }
}