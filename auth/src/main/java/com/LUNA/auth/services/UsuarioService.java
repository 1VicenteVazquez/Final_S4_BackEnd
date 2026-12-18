package com.LUNA.auth.services;

import com.LUNA.auth.dto.UsuarioRequest;
import com.LUNA.auth.dto.UsuarioResponse;
import com.LUNA.auth.dto.UsuarioUpdateRequest;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse obtenerPorId(Long id);

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request);

    void eliminar(Long id, Long idActual, String nombreActual);
}
