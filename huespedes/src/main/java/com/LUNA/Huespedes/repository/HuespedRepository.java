package com.LUNA.Huespedes.repository;

import com.LUNA.Huespedes.entity.Huesped;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HuespedRepository extends JpaRepository<Huesped, Long> {

    List<Huesped> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Huesped> findByIdAndEstadoRegistro(
            Long id, EstadoRegistro estadoRegistro);

    boolean existsByEmailAndEstadoRegistro(
            String email, EstadoRegistro estadoRegistro);

    boolean existsByTelefonoAndEstadoRegistro(
            String telefono, EstadoRegistro estadoRegistro);

    boolean existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistro(
            TipoDocumento tipoDocumento, String numeroDocumento,
            EstadoRegistro estadoRegistro);

    boolean existsByEmailAndEstadoRegistroAndIdNot(
            String email, EstadoRegistro estadoRegistro, Long id);

    boolean existsByTelefonoAndEstadoRegistroAndIdNot(
            String telefono, EstadoRegistro estadoRegistro, Long id);

    boolean existsByTipoDocumentoAndNumeroDocumentoAndEstadoRegistroAndIdNot(
            TipoDocumento tipoDocumento, String numeroDocumento,
            EstadoRegistro estadoRegistro, Long id);
}
