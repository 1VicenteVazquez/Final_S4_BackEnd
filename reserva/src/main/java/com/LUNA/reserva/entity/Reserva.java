package com.LUNA.reserva.entity;

import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.EstadoReserva;
import com.LUNA.commons.exceptions.ConflictoException;
import com.LUNA.commons.exceptions.DatoInvalidoException;
import com.LUNA.commons.utils.StringCustomUtils;
import com.LUNA.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "RESERVAS")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_RESERVA")
    private Long id;

    @Column(name = "ID_HUESPED", nullable = false)
    private Long idHuesped;

    @Column(name = "ID_HABITACION", nullable = false)
    private Long idHabitacion;

    @Column(name = "FECHA_ENTRADA", nullable = false)
    private LocalDate fechaEntrada;

    @Column(name = "FECHA_SALIDA", nullable = false)
    private LocalDate fechaSalida;

    @Column(name = "NUMERO_PERSONAS", nullable = false)
    private Integer numeroPersonas;

    @Column(name = "PRECIO_NOCHE", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioNoche;

    @Column(name = "PRECIO_TOTAL", precision = 15, scale = 2, nullable = false)
    private BigDecimal precioTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", length = 20, nullable = false)
    private EstadoReserva estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", length = 10, nullable = false)
    private EstadoRegistro estadoRegistro;

    private static void validarDatos(
            Long idHuesped,
            Long idHabitacion,
            LocalDate fechaEntrada,
            LocalDate fechaSalida,
            Integer numeroPersonas,
            Integer capacidadHabitacion,
            BigDecimal precioNoche
    ) {
        validarIdPositivo(idHuesped, "El ID del huésped debe ser positivo");
        validarIdPositivo(idHabitacion, "El ID de la habitación debe ser positivo");
        validarFechas(fechaEntrada, fechaSalida);

        ValoresNumericosUtils.validarEnteroPositivo(
                numeroPersonas, "El número de personas debe ser al menos 1");

        ValoresNumericosUtils.validarEnteroPositivo(
                capacidadHabitacion, "La capacidad de la habitación debe ser al menos 1");

        ValoresNumericosUtils.validarBigDecimalPositivo(
                precioNoche, "El precio por noche debe ser mayor que cero");

        if (numeroPersonas > capacidadHabitacion) {
            throw new ConflictoException(
                    "El número de personas supera la capacidad de la habitación"
            );
        }
    }

    private static void validarIdPositivo(Long id, String mensaje) {
        ValoresNumericosUtils.validarNumeroRequerido(id, mensaje);

        if (id <= 0) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    private static void validarFechas(LocalDate fechaEntrada, LocalDate fechaSalida) {
        StringCustomUtils.validarNoVacioGenerico(
                fechaEntrada, "La fecha de entrada es requerida");

        StringCustomUtils.validarNoVacioGenerico(
                fechaSalida, "La fecha de salida es requerida");

        if (!fechaEntrada.isBefore(fechaSalida)) {
            throw new DatoInvalidoException(
                    "La fecha de entrada debe ser anterior a la fecha de salida"
            );
        }
    }

    private void validarNoEliminada() {
        if (estadoRegistro == EstadoRegistro.ELIMINADO) {
            throw new ConflictoException("La reserva está eliminada");
        }
    }

    private void recalcularPrecioTotal() {
        long noches = ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);

        this.precioTotal = precioNoche
                .multiply(BigDecimal.valueOf(noches))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void actualizarFechas(
            LocalDate nuevaFechaEntrada,
            LocalDate nuevaFechaSalida
    ) {
        validarNoEliminada();
        validarFechas(nuevaFechaEntrada, nuevaFechaSalida);

        boolean puedeActualizar =
                estado == EstadoReserva.CONFIRMADA
                        || (estado == EstadoReserva.EN_CURSO
                        && fechaEntrada.equals(nuevaFechaEntrada));

        if (!puedeActualizar) {
            throw new ConflictoException(
                    "La reserva no permite modificar esas fechas en su estado actual"
            );
        }

        this.fechaEntrada = nuevaFechaEntrada;
        this.fechaSalida = nuevaFechaSalida;
        recalcularPrecioTotal();
    }

    public void actualizarEstado(EstadoReserva nuevoEstado) {
        validarNoEliminada();

        StringCustomUtils.validarNoVacioGenerico(
                nuevoEstado, "El estado de reserva es requerido"
        );

        if (!estado.puedeCambiarA(nuevoEstado)) {
            throw new ConflictoException(
                    "No está permitida la transición de " + estado + " a " + nuevoEstado
            );
        }

        this.estado = nuevoEstado;
    }


    public void eliminar() {
        validarNoEliminada();

        boolean puedeEliminar =
                estado == EstadoReserva.FINALIZADA
                        || estado == EstadoReserva.CANCELADA;

        if (!puedeEliminar) {
            throw new ConflictoException(
                    "Solo se pueden eliminar reservas finalizadas o canceladas"
            );
        }

        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    public static Reserva crear(
            Long idHuesped,
            Long idHabitacion,
            LocalDate fechaEntrada,
            LocalDate fechaSalida,
            Integer numeroPersonas,
            Integer capacidadHabitacion,
            BigDecimal precioNoche
    ) {
        validarDatos(
                idHuesped, idHabitacion, fechaEntrada, fechaSalida,
                numeroPersonas, capacidadHabitacion, precioNoche
        );

        Reserva reserva = Reserva.builder()
                .idHuesped(idHuesped)
                .idHabitacion(idHabitacion)
                .fechaEntrada(fechaEntrada)
                .fechaSalida(fechaSalida)
                .numeroPersonas(numeroPersonas)
                .precioNoche(precioNoche)
                .estado(EstadoReserva.CONFIRMADA)
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();

        reserva.recalcularPrecioTotal();
        return reserva;
    }
}
