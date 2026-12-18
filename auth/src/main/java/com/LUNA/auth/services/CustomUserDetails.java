package com.LUNA.auth.services;

import com.LUNA.auth.entities.Usuario;
import com.LUNA.auth.repositories.UsuarioRepository;
import com.LUNA.commons.enums.EstadoRegistro;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class CustomUserDetails implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UsuarioAutenticado loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Buscando usuario {}", username);

        Usuario usuario = usuarioRepository.findByUsernameIgnoreCaseAndEstadoRegistro(username.trim(), EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario " + username + " no encontrado"));

        return new UsuarioAutenticado(usuario);
    }

    public static final class UsuarioAutenticado extends User {
        private final Long id;

        private UsuarioAutenticado(Usuario usuario) {
            super(usuario.getUsername(), usuario.getPassword(), usuario.getRoles().stream()
                    .map(rol -> new SimpleGrantedAuthority(rol.getNombre()))
                    .collect(Collectors.toSet()));
            id = usuario.getId();
        }

        public Long getId() {
            return id;
        }
    }
}
