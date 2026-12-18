package com.LUNA.habitaciones.entity;

import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.commons.exceptions.ConflictoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HabitacionReglasContratoTest {

    @Test
    void aplicaMatrizDeCambiosManualesDelContrato() {
        Habitacion habitacion = Habitacion.crear(
                101, com.LUNA.commons.enums.TipoHabitacion.DOBLE,
                new BigDecimal("1500.00"), 2);

        habitacion.cambiarEstadoManualmente(EstadoHabitacion.LIMPIEZA);
        assertEquals(EstadoHabitacion.LIMPIEZA, habitacion.getEstado());

        habitacion.cambiarEstadoManualmente(EstadoHabitacion.MANTENIMIENTO);
        assertEquals(EstadoHabitacion.MANTENIMIENTO, habitacion.getEstado());

        habitacion.cambiarEstadoManualmente(EstadoHabitacion.DISPONIBLE);
        assertEquals(EstadoHabitacion.DISPONIBLE, habitacion.getEstado());
    }

    @Test
    void impideCambioManualHaciaOcupadaYEliminarHabitacionOcupada() {
        Habitacion habitacion = Habitacion.crear(
                101, com.LUNA.commons.enums.TipoHabitacion.DOBLE,
                new BigDecimal("1500.00"), 2);
        habitacion.cambiarEstadoPorReserva(EstadoHabitacion.OCUPADA);

        assertThrows(ConflictoException.class,
                () -> habitacion.cambiarEstadoManualmente(EstadoHabitacion.DISPONIBLE));
        assertThrows(ConflictoException.class, habitacion::eliminar);
    }
}
