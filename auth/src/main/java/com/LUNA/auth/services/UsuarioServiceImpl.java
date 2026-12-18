package com.LUNA.auth.services;

import com.LUNA.auth.dto.UsuarioRequest;
import com.LUNA.auth.dto.UsuarioResponse;
import com.LUNA.auth.dto.UsuarioUpdateRequest;
import com.LUNA.auth.entities.Rol;
import com.LUNA.auth.entities.Usuario;
import com.LUNA.auth.exceptions.ConflictoException;
import com.LUNA.auth.exceptions.DatoInvalidoException;
import com.LUNA.auth.exceptions.RecursoNoEncontradoException;
import com.LUNA.auth.mappers.UsuarioMapper;
import com.LUNA.auth.repositories.RolRepository;
import com.LUNA.auth.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

import static com.LUNA.commons.enums.EstadoRegistro.ACTIVO;
import static com.LUNA.commons.enums.EstadoRegistro.ELIMINADO;

@Service
@Transactional
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private static final String ADMIN = "ROLE_ADMIN";
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Set<UsuarioResponse> listar() {
        return usuarioRepository.findAllByEstadoRegistro(ACTIVO).stream()
                .map(usuarioMapper::entityToResponse).collect(Collectors.toSet());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        return usuarioMapper.entityToResponse(buscarActivo(id));
    }

    @Override
    public UsuarioResponse registrar(UsuarioRequest request) {
        validarUnicidad(request.username(), null);
        Set<Rol> roles = resolverRoles(request.roles());
        Usuario usuario = usuarioMapper.requestToEntity(
                request, passwordEncoder.encode(request.password()), roles);
        return usuarioMapper.entityToResponse(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = buscarActivo(id);
        Set<Rol> roles = resolverRoles(request.roles());
        if (!esAdministrador(roles)) validarOtroAdministrador(usuario);

        if (request.username() != null) {
            validarUnicidad(request.username(), id);
            usuario.setUsername(request.username());
        }
        if (request.password() != null) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        usuario.setRoles(roles);
        return usuarioMapper.entityToResponse(usuarioRepository.save(usuario));
    }

    @Override
    public void eliminar(Long id, Long idActual, String nombreActual) {
        Usuario usuario = buscarActivo(id);
        if (idActual != null ? id.equals(idActual) : usuario.getUsername().equalsIgnoreCase(nombreActual)) {
            throw new ConflictoException("No puedes eliminar tu propio usuario");
        }
        if (esAdministrador(usuario.getRoles())) {
            throw new ConflictoException("No se permite eliminar cuentas administradoras");
        }
        usuario.setEstadoRegistro(ELIMINADO);
        usuarioRepository.save(usuario);
    }

    private Usuario buscarActivo(Long id) {
        if (id == null || id <= 0) throw new DatoInvalidoException("El ID debe ser positivo");
        return usuarioRepository.findByIdAndEstadoRegistro(id, ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private void validarUnicidad(String username, Long idActual) {
        boolean duplicado = idActual == null
                ? usuarioRepository.existsByUsernameIgnoreCaseAndEstadoRegistro(username, ACTIVO)
                : usuarioRepository.existsByUsernameIgnoreCaseAndEstadoRegistroAndIdNot(username, ACTIVO, idActual);
        if (duplicado) {
            throw new ConflictoException("El nombre de usuario ya está registrado");
        }
    }

    private boolean esAdministrador(Set<Rol> roles) {
        return roles.stream().anyMatch(rol -> ADMIN.equals(rol.getNombre()));
    }

    private void validarOtroAdministrador(Usuario usuario) {
        if (esAdministrador(usuario.getRoles()) &&
                usuarioRepository.countByEstadoRegistroAndRoles_Nombre(ACTIVO, ADMIN) <= 1) {
            throw new ConflictoException("Debe quedar al menos un administrador activo");
        }
    }

    private Set<Rol> resolverRoles(Set<String> nombres) {
        return nombres.stream().map(nombre -> {
            if (!ADMIN.equals(nombre) && !"ROLE_USER".equals(nombre)) {
                throw new DatoInvalidoException("Rol no válido");
            }
            return rolRepository.findByNombre(nombre)
                    .orElseThrow(() -> new DatoInvalidoException("El rol no existe"));
        }).collect(Collectors.toSet());
    }
}
