package com.LUNA.habitaciones.repository;

import com.LUNA.commons.dto.habitaciones.HabitacionRequest;
import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.habitaciones.entity.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {

    List<Habitacion> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Habitacion> findByIdAndEstadoRegistro(
            Long id,
            EstadoRegistro estadoRegistro
    );
    boolean existsByNumeroAndEstadoRegistro(
            Integer numero,
            EstadoRegistro estadoRegistro
    );
    boolean existsByNumeroAndEstadoRegistroAndIdNot(
            Integer numero,
            EstadoRegistro estadoRegistro,
            Long id
    );
}