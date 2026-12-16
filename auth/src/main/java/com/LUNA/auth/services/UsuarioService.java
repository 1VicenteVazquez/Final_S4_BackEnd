package com.LUNA.auth.services;

import com.LUNA.auth.dto.UsuarioRequest;
import com.LUNA.auth.dto.UsuarioResponse;
import com.LUNA.auth.dto.UsuarioUpdateRequest;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse actualizar(String username, UsuarioUpdateRequest request);

    void eliminar(String username);
}