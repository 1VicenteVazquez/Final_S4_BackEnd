package com.LUNA.habitaciones.entity;

import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.TipoHabitacion;
import com.LUNA.commons.exceptions.ConflictoException;
import com.LUNA.commons.utils.StringCustomUtils;
import com.LUNA.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.*;


import java.math.BigDecimal;

@Entity
@Table(name = "HABITACIONES")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class Habitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HABITACION")
    private Long id;

    @Column(name = "NUMERO", nullable = false)
    private Integer numero;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", length = 20, nullable = false)
    private TipoHabitacion tipo;

    @Column(name = "PRECIO", precision = 12, scale = 2, nullable = false)
    private BigDecimal precio;

    @Column(name = "CAPACIDAD", nullable = false)
    private Integer capacidad;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", length = 20, nullable = false)
    private EstadoHabitacion estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", length = 10, nullable = false)
    private EstadoRegistro estadoRegistro;

    private static void validarDatos(
            Integer numero,
            TipoHabitacion tipo,
            BigDecimal precio,
            Integer capacidad
    ) {
        ValoresNumericosUtils.validarEnteroPositivo(
                numero, "El número de habitación debe ser positivo");

        StringCustomUtils.validarNoVacioGenerico(
                tipo, "El tipo de habitación es requerido");

        ValoresNumericosUtils.validarBigDecimalPositivo(
                precio, "El precio debe ser mayor que cero");

        ValoresNumericosUtils.validarEnteroPositivo(
                capacidad, "La capacidad debe ser al menos 1");
    }

    private void validarNoEliminada() {
        if (estadoRegistro == EstadoRegistro.ELIMINADO) {
            throw new ConflictoException("La habitación está eliminada");
        }
    }

    public void actualizar(
            Integer numero,
            TipoHabitacion tipo,
            BigDecimal precio,
            Integer capacidad
    ) {
        validarNoEliminada();
        validarDatos(numero, tipo, precio, capacidad);

        this.numero = numero;
        this.tipo = tipo;
        this.precio = precio;
        this.capacidad = capacidad;
    }

    public void cambiarEstadoManualmente(EstadoHabitacion nuevoEstado) {
        validarNoEliminada();

        StringCustomUtils.validarNoVacioGenerico(
                nuevoEstado, "El estado de habitación es requerido");

        ////REVISAR ESYTA VALIDACION
        boolean cambioPermitido =
                (estado == EstadoHabitacion.DISPONIBLE
                        && (nuevoEstado == EstadoHabitacion.LIMPIEZA
                        || nuevoEstado == EstadoHabitacion.MANTENIMIENTO))
                        || (estado == EstadoHabitacion.LIMPIEZA
                        && (nuevoEstado == EstadoHabitacion.DISPONIBLE
                        || nuevoEstado == EstadoHabitacion.MANTENIMIENTO))
                        || (estado == EstadoHabitacion.MANTENIMIENTO
                        && (nuevoEstado == EstadoHabitacion.DISPONIBLE
                        || nuevoEstado == EstadoHabitacion.LIMPIEZA));

        if (!cambioPermitido) {
            throw new ConflictoException(
                    "No está permitido cambiar manualmente de " + estado + " a " + nuevoEstado
            );
        }

        this.estado = nuevoEstado;
    }

    public void cambiarEstadoPorReserva(EstadoHabitacion nuevoEstado) {
        validarNoEliminada();

        StringCustomUtils.validarNoVacioGenerico(
                nuevoEstado, "El estado de habitación es requerido");

        boolean cambioPermitido =
                (estado == EstadoHabitacion.DISPONIBLE
                        && nuevoEstado == EstadoHabitacion.OCUPADA)
                        || (estado == EstadoHabitacion.OCUPADA
                        && (nuevoEstado == EstadoHabitacion.DISPONIBLE
                        || nuevoEstado == EstadoHabitacion.LIMPIEZA));

        if (!cambioPermitido) {
            throw new ConflictoException(
                    "No está permitido cambiar por reserva de " + estado + " a " + nuevoEstado
            );
        }

        this.estado = nuevoEstado;
    }

    public void eliminar() {
        validarNoEliminada();

        if (estado == EstadoHabitacion.OCUPADA) {
            throw new ConflictoException("No se puede eliminar una habitación ocupada");
        }

        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    public static Habitacion crear(
            Integer numero,
            TipoHabitacion tipo,
            BigDecimal precio,
            Integer capacidad
    ) {
        validarDatos(numero, tipo, precio, capacidad);

        return Habitacion.builder()
                .numero(numero)
                .tipo(tipo)
                .precio(precio)
                .capacidad(capacidad)
                .estado(EstadoHabitacion.DISPONIBLE)
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }
}

