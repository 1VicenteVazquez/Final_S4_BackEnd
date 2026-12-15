package com.LUNA.reserva.repository;

import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.EstadoReserva;
import com.LUNA.reserva.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Reserva> findByIdAndEstadoRegistro(
            Long id,
            EstadoRegistro estadoRegistro
    );

    boolean existsByIdHabitacionAndEstadoInAndEstadoRegistro(
            Long idHabitacion,
            Collection<EstadoReserva> estados,
            EstadoRegistro estadoRegistro
    );

    boolean existsByIdHuespedAndEstadoInAndEstadoRegistro(
            Long idHuesped,
            Collection<EstadoReserva> estados,
            EstadoRegistro estadoRegistro
    );

    List<Reserva> findAllByIdHabitacionAndEstadoInAndEstadoRegistro(
            Long idHabitacion,
            Collection<EstadoReserva> estados,
            EstadoRegistro estadoRegistro
    );
}
