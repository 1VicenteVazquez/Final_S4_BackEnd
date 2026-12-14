package com.LUNA.Huespedes.service;

import com.LUNA.Huespedes.entity.Huesped;
import com.LUNA.Huespedes.mapper.HuespedMapper;
import com.LUNA.Huespedes.repository.HuespedRepository;
import com.LUNA.commons.clients.ReservaClient;
import com.LUNA.commons.dto.huespedes.HuespedRequest;
import com.LUNA.commons.dto.huespedes.HuespedResponse;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.TipoDocumento;
import com.LUNA.commons.exceptions.ConflictoException;
import com.LUNA.commons.exceptions.RecursoNoEncontradoException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HuespedServiceImpl implements HuespedService {

    private final HuespedRepository huespedRepository;
    private final HuespedMapper huespedMapper;
    private final ReservaClient reservaClient;


    @Override
    @Transactional(readOnly = true)
    public List<HuespedResponse> listar() {

        return huespedRepository
                .findAllByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(huespedMapper::entidadAResponse)
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public HuespedResponse obtenerPorId(Long id) {

        return huespedMapper.entidadAResponse(
                obtenerHuespedActivoPorId(id));
    }


    @Override
    @Transactional(readOnly = true)
    public HuespedResponse obtenerHuespedPorIdSinEstado(Long id) {

        Huesped huesped = huespedRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Huésped no encontrado con id: " + id));

        return huespedMapper.entidadAResponse(huesped);
    }


    @Override
    @Transactional
    public HuespedResponse registrar(HuespedRequest request) {

        Huesped huesped = huespedMapper.requestAEntidad(request);

        validarUnicidad(
                huesped.getEmail(),
                huesped.getTelefono(),
                huesped.getTipoDocumento(),
                huesped.getNumeroDocumento(),
                null);

        return huespedMapper.entidadAResponse(
                huespedRepository.save(huesped));
    }


    @Override
    @Transactional
    public HuespedResponse actualizar(HuespedRequest request, Long id) {

        Huesped huesped = obtenerHuespedActivoPorId(id);

        TipoDocumento tipoDocumento =
                TipoDocumento.obtenerTipoDocumentoPorId(
                        request.idTipoDocumento());

        String email = Huesped.normalizarEmail(request.email());

        String telefono = Huesped.normalizarTexto(request.telefono());

        String numeroDocumento =
                Huesped.normalizarTexto(request.numeroDocumento());

        Huesped.validarDatos(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                email,
                telefono,
                tipoDocumento,
                numeroDocumento,
                request.nacionalidad());

        validarUnicidad(
                email,
                telefono,
                tipoDocumento,
                numeroDocumento,
                id);

        huesped.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                email,
                telefono,
                tipoDocumento,
                numeroDocumento,
                request.nacionalidad());

        return huespedMapper.entidadAResponse(
                huespedRepository.save(huesped));
    }


    @Override
    @Transactional
    public void eliminar(Long id) {

        Huesped huesped = obtenerHuespedActivoPorId(id);

        validarReservasVigentes(id);

        huesped.eliminar();

        huespedRepository.save(huesped);
    }


    private Huesped obtenerHuespedActivoPorId(Long id) {

        return huespedRepository
                .findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Huésped activo no encontrado con id: " + id));
    }


    private void validarUnicidad(
            String email,
            String telefono,
            TipoDocumento tipoDocumento,
            String numeroDocumento,
            Long id) {

        boolean emailDuplicado = id == null
                ? huespedRepository.existsByEmailAndEstadoRegistro(
                email, EstadoRegistro.ACTIVO)
                : huespedRepository.existsByEmailAndEstadoRegistroAndIdNot(
                email, EstadoRegistro.ACTIVO, id);

        if (emailDuplicado)
            throw new ConflictoException("El email ya está registrado");


        boolean telefonoDuplicado = id == null
                ? huespedRepository.existsByTelefonoAndEstadoRegistro(
                telefono, EstadoRegistro.ACTIVO)
                : huespedRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                telefono, EstadoRegistro.ACTIVO, id);

        if (telefonoDuplicado)
            throw new ConflictoException("El teléfono ya está registrado");


        boolean documentoDuplicado = id == null
                ? huespedRepository
                .existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistro(
                        tipoDocumento, numeroDocumento, EstadoRegistro.ACTIVO)
                : huespedRepository
                .existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistroAndIdNot(
                        tipoDocumento, numeroDocumento, EstadoRegistro.ACTIVO, id);

        if (documentoDuplicado)
            throw new ConflictoException(
                    "El tipo y número de documento ya están registrados");
    }


    private void validarReservasVigentes(Long id) {

        Boolean tieneReservas;

        try {

            tieneReservas = reservaClient.tieneReservasVigentes(id);

        } catch (FeignException e) {

            if (e.status() < 0 || e.status() == 502
                    || e.status() == 503 || e.status() == 504) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "El microservicio de reservas no está disponible", e);
            }

            throw e;
        }

        if (tieneReservas == null)
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible consultar las reservas del huésped");

        if (Boolean.TRUE.equals(tieneReservas))
            throw new ConflictoException(
                    "No se puede eliminar un huésped con reservas vigentes");
    }
}
