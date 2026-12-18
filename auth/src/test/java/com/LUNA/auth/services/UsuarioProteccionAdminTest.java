package com.LUNA.auth.services;

import com.LUNA.auth.entities.Rol;
import com.LUNA.auth.entities.Usuario;
import com.LUNA.auth.exceptions.ConflictoException;
import com.LUNA.auth.repositories.UsuarioRepository;
import com.LUNA.commons.enums.EstadoRegistro;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioProteccionAdminTest {

    @Test
    void noPermiteEliminarNingunaCuentaAdministradora() {
        Usuario admin = usuarioConRol("ROLE_ADMIN");
        AtomicBoolean guardado = new AtomicBoolean();
        UsuarioServiceImpl servicio = servicioConUsuario(admin, guardado);

        assertThrows(ConflictoException.class,
                () -> servicio.eliminar(2L, 1L, "operador"));
        assertEquals(EstadoRegistro.ACTIVO, admin.getEstadoRegistro());
        assertTrue(!guardado.get());
    }

    @Test
    void permiteBorradoLogicoDeCuentaNoAdministradora() {
        Usuario usuario = usuarioConRol("ROLE_USER");
        AtomicBoolean guardado = new AtomicBoolean();
        UsuarioServiceImpl servicio = servicioConUsuario(usuario, guardado);

        servicio.eliminar(2L, 1L, "operador");

        assertEquals(EstadoRegistro.ELIMINADO, usuario.getEstadoRegistro());
        assertTrue(guardado.get());
    }

    private Usuario usuarioConRol(String nombreRol) {
        Rol rol = new Rol();
        rol.setNombre(nombreRol);
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setUsername("cuentaPrueba");
        usuario.setEstadoRegistro(EstadoRegistro.ACTIVO);
        usuario.setRoles(Set.of(rol));
        return usuario;
    }

    private UsuarioServiceImpl servicioConUsuario(Usuario usuario, AtomicBoolean guardado) {
        UsuarioRepository repositorio = (UsuarioRepository) Proxy.newProxyInstance(
                UsuarioRepository.class.getClassLoader(),
                new Class<?>[]{UsuarioRepository.class},
                (proxy, metodo, argumentos) -> switch (metodo.getName()) {
                    case "findByIdAndEstadoRegistro" -> Optional.of(usuario);
                    case "save" -> {
                        guardado.set(true);
                        yield argumentos[0];
                    }
                    default -> throw new UnsupportedOperationException(metodo.getName());
                });

        return new UsuarioServiceImpl(repositorio, null, null, null);
    }
}
