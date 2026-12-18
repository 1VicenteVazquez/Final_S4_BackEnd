package com.LUNA.auth.repositories;

import com.LUNA.auth.entities.Usuario;
import com.LUNA.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);

    Optional<Usuario> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);

    Optional<Usuario> findByUsernameIgnoreCaseAndEstadoRegistro(String username, EstadoRegistro estadoRegistro);

    boolean existsByUsernameIgnoreCaseAndEstadoRegistro(String username, EstadoRegistro estadoRegistro);

    boolean existsByUsernameIgnoreCaseAndEstadoRegistroAndIdNot(
            String username, EstadoRegistro estadoRegistro, Long id);

    long countByEstadoRegistroAndRoles_Nombre(EstadoRegistro estadoRegistro, String nombre);
}
