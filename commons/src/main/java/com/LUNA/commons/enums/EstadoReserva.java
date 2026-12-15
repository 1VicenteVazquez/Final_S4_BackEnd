package com.LUNA.commons.enums;

import com.LUNA.commons.exceptions.DatoInvalidoException;
import com.LUNA.commons.utils.ValoresNumericosUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

@RequiredArgsConstructor
@Getter
public enum EstadoReserva {

    CONFIRMADA(1, "Reserva creada") {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return EnumSet.of(EN_CURSO, CANCELADA);
        }

        @Override
        public boolean permiteModificarFechas() {
            return true;
        }

        @Override
        public boolean permiteModificarFechaEntrada() {
            return true;
        }

        @Override
        public boolean permiteModificarFechaSalida() {
            return true;
        }

        @Override
        public boolean permiteEliminar() {
            return false;
        }
    },

    EN_CURSO(2, "Check-in realizado") {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return EnumSet.of(FINALIZADA);
        }

        @Override
        public boolean permiteModificarFechas() {
            return true;
        }

        @Override
        public boolean permiteModificarFechaEntrada() {
            return false;
        }

        @Override
        public boolean permiteModificarFechaSalida() {
            return true;
        }

        @Override
        public boolean permiteEliminar() {
            return false;
        }
    },

    FINALIZADA(3, "Check-out realizado") {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return Set.of();
        }

        @Override
        public boolean permiteModificarFechas() {
            return false;
        }

        @Override
        public boolean permiteModificarFechaEntrada() {
            return false;
        }

        @Override
        public boolean permiteModificarFechaSalida() {
            return false;
        }

        @Override
        public boolean permiteEliminar() {
            return true;
        }
    },

    CANCELADA(4, "Reserva cancelada") {
        @Override
        public Set<EstadoReserva> puedeCambiar() {
            return Set.of();
        }

        @Override
        public boolean permiteModificarFechas() {
            return false;
        }

        @Override
        public boolean permiteModificarFechaEntrada() {
            return false;
        }

        @Override
        public boolean permiteModificarFechaSalida() {
            return false;
        }

        @Override
        public boolean permiteEliminar() {
            return true;
        }
    };

    private final Integer id;
    private final String descripcion;

    public abstract Set<EstadoReserva> puedeCambiar();

    public abstract boolean permiteModificarFechas();

    public abstract boolean permiteModificarFechaEntrada();

    public abstract boolean permiteModificarFechaSalida();

    public abstract boolean permiteEliminar();

    public boolean puedeCambiarA(EstadoReserva nuevoEstado) {
        return puedeCambiar().contains(nuevoEstado);
    }

    public static EstadoReserva obtenerPorId(Integer id) {
        ValoresNumericosUtils.validarEnteroPositivo(
                id, "El ID del estado de reserva debe estar entre 1 y 4"
        );

        for (EstadoReserva estado : values()) {
            if (Objects.equals(estado.id, id)) {
                return estado;
            }
        }

        throw new DatoInvalidoException(
                "El ID del estado de reserva debe estar entre 1 y 4"
        );
    }
}
