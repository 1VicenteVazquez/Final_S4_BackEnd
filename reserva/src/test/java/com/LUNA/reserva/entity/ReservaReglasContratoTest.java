package com.LUNA.reserva.entity;

import com.LUNA.commons.enums.EstadoReserva;
import com.LUNA.commons.exceptions.ConflictoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReservaReglasContratoTest {

    @Test
    void creaYRecalculaTotalConElPrecioCongelado() {
        Reserva reserva = crearReserva();
        assertEquals(new BigDecimal("3000.00"), reserva.getPrecioTotal());

        reserva.actualizarFechas(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 24));
        assertEquals(new BigDecimal("6000.00"), reserva.getPrecioTotal());
    }

    @Test
    void despuesDeCheckInSoloPermiteModificarFechaSalida() {
        Reserva reserva = crearReserva();
        reserva.actualizarEstado(EstadoReserva.EN_CURSO);

        assertThrows(ConflictoException.class,
                () -> reserva.actualizarFechas(
                        LocalDate.of(2026, 12, 19), LocalDate.of(2026, 12, 22)));

        reserva.actualizarFechas(
                LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 23));
        assertEquals(new BigDecimal("7500.00"), reserva.getPrecioTotal());
    }

    @Test
    void soloPermiteTransicionesDeEstadoContractuales() {
        Reserva reserva = crearReserva();
        reserva.actualizarEstado(EstadoReserva.CANCELADA);

        assertThrows(ConflictoException.class,
                () -> reserva.actualizarEstado(EstadoReserva.CONFIRMADA));
    }

    private Reserva crearReserva() {
        return Reserva.crear(
                1L, 2L,
                LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 20),
                2, 2, new BigDecimal("1500.00"));
    }
}
