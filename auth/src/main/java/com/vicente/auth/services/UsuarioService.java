package com.vicente.auth.services;

import com.vicente.auth.dto.UsuarioRequest;
import com.vicente.auth.dto.UsuarioResponse;
import com.vicente.auth.dto.UsuarioUpdateRequest;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse actualizar(String username, UsuarioUpdateRequest request);

    void eliminar(String username);
}