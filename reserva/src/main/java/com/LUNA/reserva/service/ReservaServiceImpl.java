package com.LUNA.reserva.service;

import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.dto.huespedes.HuespedResponse;
import com.LUNA.commons.dto.reservas.ReservaActualizarRequest;
import com.LUNA.commons.dto.reservas.ReservaRequest;
import com.LUNA.commons.dto.reservas.ReservaResponse;
import com.LUNA.commons.dto.reservas.ReservasPorEstadoResponse;
import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.EstadoReserva;
import com.LUNA.commons.exceptions.ConflictoException;
import com.LUNA.commons.exceptions.DatoInvalidoException;
import com.LUNA.commons.exceptions.RecursoNoEncontradoException;
import com.LUNA.commons.exceptions.ServicioNoDisponibleException;
import com.LUNA.commons.utils.ValoresNumericosUtils;
import com.LUNA.reserva.client.HabitacionClient;
import com.LUNA.reserva.client.HuespedClient;
import com.LUNA.reserva.entity.Reserva;
import com.LUNA.reserva.mapper.ReservaMapper;
import com.LUNA.reserva.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private static final Set<EstadoReserva> ESTADOS_RESERVA_VIGENTE =
            Set.of(EstadoReserva.CONFIRMADA, EstadoReserva.EN_CURSO);

    private static final Integer ESTADO_DISPONIBLE =
            EstadoHabitacion.DISPONIBLE.getId();

    private static final Integer ESTADO_OCUPADA =
            EstadoHabitacion.OCUPADA.getId();

    private static final Integer ESTADO_LIMPIEZA =
            EstadoHabitacion.LIMPIEZA.getId();

    private final ReservaRepository reservaRepository;
    private final ReservaMapper reservaMapper;
    private final HuespedClient huespedClient;
    private final HabitacionClient habitacionClient;

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponse> listar() {
        return reservaRepository
                .findAllByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(this::construirRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaResponse obtenerPorId(Long id) {
        validarIdPositivo(id, "El ID de la reserva debe ser positivo");

        Reserva reserva = reservaRepository
                .findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Reserva no encontrada con id: " + id
                ));

        return construirRespuesta(reserva);
    }

    @Override
    @Transactional
    public ReservaResponse registrar(ReservaRequest request) {
        if (request == null) {
            throw new DatoInvalidoException(
                    "Los datos de la reserva son requeridos");
        }

        validarRequest(request);

        HuespedResponse huesped =
                huespedClient.obtenerPorIdSinEstado(request.idHuesped());

        validarHuespedActivo(huesped);

        HabitacionResponse habitacion =
                habitacionClient.obtenerPorIdSinEstado(request.idHabitacion());

        validarHabitacionDisponible(habitacion);

        boolean tieneReservaVigente =
                reservaRepository.existsByIdHabitacionAndEstadoInAndEstadoRegistro(
                        request.idHabitacion(),
                        ESTADOS_RESERVA_VIGENTE,
                        EstadoRegistro.ACTIVO
                );

        if (tieneReservaVigente) {
            throw new ConflictoException(
                    "La habitación ya tiene una reserva vigente");
        }

        habitacionClient.cambiarEstadoPorReserva(
                request.idHabitacion(),
                ESTADO_OCUPADA
        );

        try {
            Reserva reserva = reservaMapper.requestAEntidad(
                    request,
                    habitacion.capacidad(),
                    habitacion.precio()
            );

            Reserva guardada = reservaRepository.saveAndFlush(reserva);

            HabitacionResponse habitacionActualizada =
                    habitacionClient.obtenerPorIdSinEstado(
                            request.idHabitacion());

            if (habitacionActualizada == null) {
                throw new ServicioNoDisponibleException(
                        "Habitaciones devolvió una respuesta vacía");
            }

            return reservaMapper.entidadAResponse(
                    guardada,
                    huesped,
                    habitacionActualizada
            );
        } catch (RuntimeException errorOriginal) {
            compensarHabitacion(request.idHabitacion(), errorOriginal);
            throw errorOriginal;
        }
    }

    @Override
    @Transactional
    public ReservaResponse actualizar(
            Long id,
            ReservaActualizarRequest request
    ) {
        validarIdPositivo(id, "El ID de la reserva debe ser positivo");

        if (request == null) {
            throw new DatoInvalidoException(
                    "Los datos de actualización son requeridos");
        }

        Reserva reserva = reservaRepository
                .findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Reserva no encontrada con id: " + id
                ));

        if (request.idHuesped() != null
                && !request.idHuesped().equals(reserva.getIdHuesped())) {
            throw new ConflictoException(
                    "No se puede cambiar el huésped de una reserva");
        }

        if (request.idHabitacion() != null
                && !request.idHabitacion().equals(reserva.getIdHabitacion())) {
            throw new ConflictoException(
                    "No se puede cambiar la habitación de una reserva");
        }

        reserva.actualizarFechas(
                request.fechaEntrada(),
                request.fechaSalida()
        );

        Reserva actualizada = reservaRepository.saveAndFlush(reserva);
        return construirRespuesta(actualizada);
    }

    @Override
    @Transactional
    public ReservaResponse cambiarEstado(Long idReserva, Integer idEstado) {
        validarIdPositivo(
                idReserva,
                "El ID de la reserva debe ser positivo"
        );

        EstadoReserva nuevoEstado = EstadoReserva.obtenerPorId(idEstado);

        Reserva reserva = reservaRepository
                .findByIdAndEstadoRegistro(idReserva, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Reserva no encontrada con id: " + idReserva
                ));

        if (!reserva.getEstado().puedeCambiarA(nuevoEstado)) {
            throw new ConflictoException(
                    "No está permitida la transición de "
                            + reserva.getEstado() + " a " + nuevoEstado
            );
        }

        HuespedResponse huesped =
                huespedClient.obtenerPorIdSinEstado(reserva.getIdHuesped());
        HabitacionResponse habitacion =
                habitacionClient.obtenerPorIdSinEstado(reserva.getIdHabitacion());

        if (huesped == null || habitacion == null) {
            throw new ServicioNoDisponibleException(
                    "Un microservicio devolvió una respuesta vacía");
        }

        if (habitacion.estadoRegistro() != EstadoRegistro.ACTIVO
                || habitacion.estado() != EstadoHabitacion.OCUPADA) {
            throw new ConflictoException(
                    "La habitación asociada a la reserva no está ocupada y activa"
            );
        }

        EstadoHabitacion estadoHabitacionRespuesta = switch (nuevoEstado) {
            case CONFIRMADA -> throw new ConflictoException(
                    "No está permitida la transición a CONFIRMADA"
            );
            case EN_CURSO -> EstadoHabitacion.OCUPADA;
            case FINALIZADA -> EstadoHabitacion.LIMPIEZA;
            case CANCELADA -> EstadoHabitacion.DISPONIBLE;
        };

        boolean requiereCambioHabitacion =
                estadoHabitacionRespuesta != habitacion.estado();

        try {
            if (requiereCambioHabitacion) {
                habitacionClient.cambiarEstadoPorReserva(
                        reserva.getIdHabitacion(),
                        estadoHabitacionRespuesta.getId()
                );
            }

            reserva.actualizarEstado(nuevoEstado);
            Reserva actualizada = reservaRepository.saveAndFlush(reserva);

            HabitacionResponse habitacionActualizada = new HabitacionResponse(
                    habitacion.id(),
                    habitacion.numero(),
                    habitacion.tipo(),
                    habitacion.precio(),
                    habitacion.capacidad(),
                    estadoHabitacionRespuesta,
                    habitacion.estadoRegistro()
            );

            return reservaMapper.entidadAResponse(
                    actualizada,
                    huesped,
                    habitacionActualizada
            );
        } catch (RuntimeException errorOriginal) {
            if (requiereCambioHabitacion) {
                compensarCambioHabitacion(
                        reserva.getIdHabitacion(),
                        estadoHabitacionRespuesta,
                        errorOriginal
                );
            }
            throw errorOriginal;
        }
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        validarIdPositivo(id, "El ID de la reserva debe ser positivo");

        Reserva reserva = reservaRepository
                .findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Reserva no encontrada con id: " + id
                ));

        reserva.eliminar();
        reservaRepository.saveAndFlush(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tieneReservasVigentes(Long idHuesped) {
        validarIdPositivo(idHuesped, "El ID del huésped debe ser positivo");

        return reservaRepository.existsByIdHuespedAndEstadoInAndEstadoRegistro(
                idHuesped,
                ESTADOS_RESERVA_VIGENTE,
                EstadoRegistro.ACTIVO
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Integer obtenerNumeroPersonasVigentePorHabitacion(
            Long idHabitacion
    ) {
        validarIdPositivo(
                idHabitacion,
                "El ID de la habitación debe ser positivo"
        );

        return reservaRepository
                .findAllByIdHabitacionAndEstadoInAndEstadoRegistro(
                        idHabitacion,
                        ESTADOS_RESERVA_VIGENTE,
                        EstadoRegistro.ACTIVO
                )
                .stream()
                .mapToInt(Reserva::getNumeroPersonas)
                .max()
                .orElse(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponse> obtenerHistorico() {
        return reservaRepository.findAll()
                .stream()
                .map(this::construirRespuesta)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservasPorEstadoResponse obtenerReservasPorEstado() {
        Map<EstadoReserva, List<ReservaResponse>> porEstado =
                new EnumMap<>(EstadoReserva.class);

        for (EstadoReserva estado : EstadoReserva.values()) {
            porEstado.put(estado, new ArrayList<>());
        }

        for (Reserva reserva : reservaRepository.findAll()) {
            porEstado.get(reserva.getEstado()).add(construirRespuesta(reserva));
        }

        return new ReservasPorEstadoResponse(porEstado);
    }

    private ReservaResponse construirRespuesta(Reserva reserva) {
        HuespedResponse huesped =
                huespedClient.obtenerPorIdSinEstado(reserva.getIdHuesped());

        HabitacionResponse habitacion =
                habitacionClient.obtenerPorIdSinEstado(reserva.getIdHabitacion());

        if (huesped == null || habitacion == null) {
            throw new ServicioNoDisponibleException(
                    "Un microservicio devolvió una respuesta vacía");
        }

        return reservaMapper.entidadAResponse(reserva, huesped, habitacion);
    }

    private void validarRequest(ReservaRequest request) {
        validarIdPositivo(
                request.idHuesped(),
                "El ID del huésped debe ser positivo"
        );
        validarIdPositivo(
                request.idHabitacion(),
                "El ID de la habitación debe ser positivo"
        );

        if (request.fechaEntrada() == null || request.fechaSalida() == null) {
            throw new DatoInvalidoException(
                    "Las fechas de entrada y salida son requeridas");
        }

        LocalDate fechaEntrada = request.fechaEntrada();
        LocalDate fechaSalida = request.fechaSalida();
        if (!fechaEntrada.isBefore(fechaSalida)) {
            throw new DatoInvalidoException(
                    "La fecha de entrada debe ser anterior a la fecha de salida");
        }

        ValoresNumericosUtils.validarEnteroPositivo(
                request.numeroPersonas(),
                "El número de personas debe ser al menos 1");
    }

    private void validarIdPositivo(Long id, String mensaje) {
        ValoresNumericosUtils.validarNumeroRequerido(id, mensaje);
        if (id <= 0) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    private void validarHuespedActivo(HuespedResponse huesped) {
        if (huesped == null) {
            throw new ServicioNoDisponibleException(
                    "Huéspedes devolvió una respuesta vacía");
        }

        if (huesped.estadoRegistro() != EstadoRegistro.ACTIVO) {
            throw new ConflictoException(
                    "No se puede reservar con un huésped eliminado");
        }
    }

    private void validarHabitacionDisponible(
            HabitacionResponse habitacion
    ) {
        if (habitacion == null) {
            throw new ServicioNoDisponibleException(
                    "Habitaciones devolvió una respuesta vacía");
        }

        if (habitacion.estadoRegistro() != EstadoRegistro.ACTIVO) {
            throw new ConflictoException(
                    "No se puede reservar una habitación eliminada");
        }

        if (habitacion.estado() != EstadoHabitacion.DISPONIBLE) {
            throw new ConflictoException(
                    "La habitación no está disponible");
        }
    }

    private void compensarHabitacion(
            Long idHabitacion,
            RuntimeException errorOriginal
    ) {
        try {
            habitacionClient.cambiarEstadoPorReserva(
                    idHabitacion,
                    ESTADO_DISPONIBLE
            );
        } catch (RuntimeException errorCompensacion) {
            ServicioNoDisponibleException error =
                    new ServicioNoDisponibleException(
                            "Falló la operación de reserva y no fue posible "
                                    + "restaurar la habitación");
            error.addSuppressed(errorOriginal);
            error.addSuppressed(errorCompensacion);
            throw error;
        }
    }

    private void compensarCambioHabitacion(
            Long idHabitacion,
            EstadoHabitacion estadoDestinoEsperado,
            RuntimeException errorOriginal
    ) {
        try {
            HabitacionResponse habitacionActual =
                    habitacionClient.obtenerPorIdSinEstado(idHabitacion);

            if (habitacionActual == null) {
                throw new ServicioNoDisponibleException(
                        "Habitaciones devolvió una respuesta vacía al verificar la compensación"
                );
            }

            if (habitacionActual.estado() == EstadoHabitacion.OCUPADA) {
                return;
            }

            if (habitacionActual.estado() != estadoDestinoEsperado) {
                throw new ServicioNoDisponibleException(
                        "No fue posible confirmar el estado de la habitación para compensarlo"
                );
            }

            habitacionClient.cambiarEstadoPorReserva(
                    idHabitacion,
                    ESTADO_OCUPADA
            );
        } catch (RuntimeException errorCompensacion) {
            ServicioNoDisponibleException error =
                    new ServicioNoDisponibleException(
                            "Falló el cambio de estado de la reserva y no fue posible "
                                    + "restaurar la habitación a OCUPADA"
                    );
            error.addSuppressed(errorOriginal);
            error.addSuppressed(errorCompensacion);
            throw error;
        }
    }
}
