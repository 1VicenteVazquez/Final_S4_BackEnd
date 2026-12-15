package com.LUNA.commons.enums;

import com.LUNA.commons.exceptions.DatoInvalidoException;

import java.util.Map;
import java.util.Optional;
import java.util.EnumSet;
import java.util.Set;

public enum EstadoHabitacion{

    DISPONIBLE(
            1,
            "Lista para asignarse. Único estado desde el que se puede crear una reserva"
    ) {
        @Override
        public Set<EstadoHabitacion> cambiosManualesPermitidos() {
            return EnumSet.of(LIMPIEZA, MANTENIMIENTO);
        }

        @Override
        public Set<EstadoHabitacion> cambiosAutomaticosPermitidos() {
            return EnumSet.of(OCUPADA);
        }

        @Override
        public boolean permiteEliminar() {
            return true;
        }
    },
    OCUPADA(
            2,
            "Asignada a una reserva vigente. Nadie puede cambiarla manualmente"
    ) {
        @Override
        public Set<EstadoHabitacion> cambiosManualesPermitidos() {
            return Set.of();
        }

        @Override
        public Set<EstadoHabitacion> cambiosAutomaticosPermitidos() {
            return EnumSet.of(DISPONIBLE, LIMPIEZA);
        }

        @Override
        public boolean permiteEliminar() {
            return false;
        }
    },
    LIMPIEZA(
            3,
            "Queda así tras el check-out. No se puede reservar hasta que un ADMIN la pase a DISPONIBLE"
    ) {
        @Override
        public Set<EstadoHabitacion> cambiosManualesPermitidos() {
            return EnumSet.of(DISPONIBLE, MANTENIMIENTO);
        }

        @Override
        public Set<EstadoHabitacion> cambiosAutomaticosPermitidos() {
            return Set.of();
        }

        @Override
        public boolean permiteEliminar() {
            return true;
        }
    },
    MANTENIMIENTO(
            4,
            "En reparación. No se puede reservar hasta que un ADMIN la pase a DISPONIBLE"
    ) {
        @Override
        public Set<EstadoHabitacion> cambiosManualesPermitidos() {
            return EnumSet.of(DISPONIBLE, LIMPIEZA);
        }

        @Override
        public Set<EstadoHabitacion> cambiosAutomaticosPermitidos() {
            return Set.of();
        }

        @Override
        public boolean permiteEliminar() {
            return true;
        }
    };

    private static final Map<Integer, EstadoHabitacion> POR_ID = Map.of(
            1, DISPONIBLE,
            2, OCUPADA,
            3, LIMPIEZA,
            4, MANTENIMIENTO
    );

    private final Integer id;
    private final String descripcion;

    public abstract Set<EstadoHabitacion> cambiosManualesPermitidos();

    public abstract Set<EstadoHabitacion> cambiosAutomaticosPermitidos();

    public abstract boolean permiteEliminar();

    public boolean permiteCambioManualA(EstadoHabitacion destino) {
        return cambiosManualesPermitidos().contains(destino);
    }

    public boolean permiteCambioAutomaticoA(EstadoHabitacion destino) {
        return cambiosAutomaticosPermitidos().contains(destino);
    }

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
