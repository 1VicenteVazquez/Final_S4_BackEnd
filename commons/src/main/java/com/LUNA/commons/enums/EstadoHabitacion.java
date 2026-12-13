package com.LUNA.commons.enums;

import com.LUNA.commons.exceptions.DatoInvalidoException;

import java.util.Map;
import java.util.Optional;

public enum EstadoHabitacion{

    DISPONIBLE(
            1,
            "Lista para asignarse. Único estado desde el que se puede crear una reserva"
    ),
    OCUPADA(
            2,
            "Asignada a una reserva vigente. Nadie puede cambiarla manualmente"
    ),
    LIMPIEZA(
            3,
            "Queda así tras el check-out. No se puede reservar hasta que un ADMIN la pase a DISPONIBLE"
    ),
    MANTENIMIENTO(
            4,
            "En reparación. No se puede reservar hasta que un ADMIN la pase a DISPONIBLE"
    );

    private static final Map<Integer, EstadoHabitacion> POR_ID = Map.of(
            1, DISPONIBLE,
            2, OCUPADA,
            3, LIMPIEZA,
            4, MANTENIMIENTO
    );

    private final Integer id;
    private final String descripcion;

    EstadoHabitacion(Integer id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public Integer getId()  {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstadoHabitacion obtenerPorId(Integer id) {
        return Optional.ofNullable(id)
                .map(POR_ID::get)
                .orElseThrow(() ->
                        new DatoInvalidoException(
                                "El ID del estado de habitación debe estar entre 1 y 4."
                        )
                );
    }
}