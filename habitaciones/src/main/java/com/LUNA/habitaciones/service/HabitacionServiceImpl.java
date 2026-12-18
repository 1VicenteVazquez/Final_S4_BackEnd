package com.LUNA.habitaciones.service;

import com.LUNA.commons.dto.habitaciones.HabitacionRequest;
import com.LUNA.commons.dto.habitaciones.HabitacionResponse;
import com.LUNA.commons.enums.EstadoHabitacion;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.exceptions.ConflictoException;
import com.LUNA.commons.exceptions.DatoInvalidoException;
import com.LUNA.commons.exceptions.RecursoNoEncontradoException;
import com.LUNA.commons.exceptions.ServicioNoDisponibleException;
import com.LUNA.commons.utils.ValoresNumericosUtils;
import com.LUNA.habitaciones.client.ReservaClient;
import com.LUNA.habitaciones.entity.Habitacion;
import com.LUNA.habitaciones.mapper.HabitacionMapper;
import com.LUNA.habitaciones.repository.HabitacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HabitacionServiceImpl implements HabitacionService {

    private final HabitacionRepository habitacionRepository;
    private final HabitacionMapper habitacionMapper;
    private final ReservaClient reservaClient;

    @Override
    @Transactional(readOnly = true)
    public List<HabitacionResponse> listar() {
        return habitacionRepository
                .findAllByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(habitacionMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HabitacionResponse obtenerPorId(Long id) {
        return habitacionMapper.entidadAResponse(
                obtenerHabitacionActiva(id)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public HabitacionResponse obtenerHabitacionPorIdSinEstado(Long id) {
        validarIdPositivo(id);

        Habitacion habitacion = habitacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Habitación no encontrada con id: " + id
                ));

        return habitacionMapper.entidadAResponse(habitacion);
    }

    @Override
    @Transactional
    public HabitacionResponse registrar(HabitacionRequest request) {
        validarRequest(request);

        Habitacion habitacion = habitacionMapper.requestAEntidad(request);
        validarUnicidadNumero(habitacion.getNumero(), null);

        return habitacionMapper.entidadAResponse(
                habitacionRepository.saveAndFlush(habitacion)
        );
    }

    @Override
    @Transactional
    public HabitacionResponse actualizar(HabitacionRequest request, Long id) {
        validarIdPositivo(id);
        validarRequest(request);

        Habitacion habitacion = obtenerHabitacionActiva(id);
        validarUnicidadNumero(request.numero(), id);
        validarCapacidadVigente(habitacion, request.capacidad());

        // El contrato indica que PUT ignora cualquier estado recibido.
        habitacion.actualizar(
                request.numero(),
                request.tipo(),
                request.precio(),
                request.capacidad()
        );

        return habitacionMapper.entidadAResponse(
                habitacionRepository.saveAndFlush(habitacion)
        );
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Habitacion habitacion = obtenerHabitacionActiva(id);
        habitacion.eliminar();
        habitacionRepository.saveAndFlush(habitacion);
    }

    @Override
    @Transactional
    public void cambiarEstadoManualmente(Long id, Integer idEstado) {
        Habitacion habitacion = obtenerHabitacionActiva(id);
        EstadoHabitacion nuevoEstado =
                EstadoHabitacion.obtenerPorId(idEstado);

        habitacion.cambiarEstadoManualmente(nuevoEstado);
        habitacionRepository.saveAndFlush(habitacion);
    }

    @Override
    @Transactional
    public void cambiarEstadoPorReserva(
            Long id,
            EstadoHabitacion nuevoEstado
    ) {
        Habitacion habitacion = habitacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Habitación no encontrada con id: " + id
                ));

        if (habitacion.getEstadoRegistro() == EstadoRegistro.ELIMINADO) {
            throw new ConflictoException(
                    "No se puede cambiar el estado de una habitación eliminada"
            );
        }

        habitacion.cambiarEstadoPorReserva(nuevoEstado);
        habitacionRepository.saveAndFlush(habitacion);
    }

    @Override
    @Transactional
    public void restaurarOcupacion(Long id, Integer idEstadoEsperado) {
        Habitacion habitacion = obtenerHabitacionActiva(id);
        habitacion.restaurarOcupacion(EstadoHabitacion.obtenerPorId(idEstadoEsperado));
        habitacionRepository.saveAndFlush(habitacion);
    }

    private Habitacion obtenerHabitacionActiva(Long id) {
        validarIdPositivo(id);

        return habitacionRepository
                .findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Habitación activa no encontrada con id: " + id
                ));
    }

    private void validarUnicidadNumero(Integer numero, Long idActual) {
        boolean duplicado = idActual == null
                ? habitacionRepository.existsByNumeroAndEstadoRegistro(
                        numero, EstadoRegistro.ACTIVO)
                : habitacionRepository.existsByNumeroAndEstadoRegistroAndIdNot(
                        numero, EstadoRegistro.ACTIVO, idActual);

        if (duplicado) {
            throw new ConflictoException(
                    "El número de habitación ya está registrado"
            );
        }
    }

    private void validarCapacidadVigente(
            Habitacion habitacion,
            Integer nuevaCapacidad
    ) {
        if (nuevaCapacidad >= habitacion.getCapacidad()) {
            return;
        }

        Integer numeroPersonasVigente =
                reservaClient.obtenerNumeroPersonasVigente(habitacion.getId());

        if (numeroPersonasVigente == null) {
            throw new ServicioNoDisponibleException(
                    "Reservas devolvió una respuesta vacía"
            );
        }

        if (nuevaCapacidad < numeroPersonasVigente) {
            throw new ConflictoException(
                    "La capacidad no puede ser menor que el número de personas "
                            + "de la reserva vigente"
            );
        }
    }

    private void validarRequest(HabitacionRequest request) {
        if (request == null) {
            throw new DatoInvalidoException(
                    "Los datos de la habitación son requeridos"
            );
        }
    }

    private void validarIdPositivo(Long id) {
        ValoresNumericosUtils.validarNumeroRequerido(
                id,
                "El ID de la habitación es requerido"
        );

        if (id <= 0) {
            throw new DatoInvalidoException(
                    "El ID de la habitación debe ser positivo"
            );
        }
    }
}
