package com.LUNA.Huespedes.mapper;

import com.LUNA.Huespedes.entity.Huesped;
import com.LUNA.commons.dto.huespedes.HuespedRequest;
import com.LUNA.commons.dto.huespedes.HuespedResponse;
import com.LUNA.commons.enums.TipoDocumento;
import com.LUNA.commons.mapper.CommonMapper;
import org.springframework.stereotype.Component;

@Component
public class HuespedMapper implements CommonMapper<HuespedRequest, HuespedResponse, Huesped> {

    @Override
    public Huesped requestAEntidad(HuespedRequest request) {

        return request == null
                ? null
                : Huesped.crear(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.email(),
                request.telefono(),
                TipoDocumento.obtenerTipoDocumentoPorId(request.idTipoDocumento()),
                request.numeroDocumento(),
                request.nacionalidad());
    }

    @Override
    public HuespedResponse entidadAResponse(Huesped entidad) {

        return entidad == null
                ? null
                : new HuespedResponse(
                entidad.getId(),
                entidad.obtenerNombreCompleto(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidad.getTipoDocumento().getDescripcion(),
                entidad.getTipoDocumento().getId(),
                entidad.getNumeroDocumento(),
                entidad.getNacionalidad(),
                entidad.getEstadoRegistro());
    }
}