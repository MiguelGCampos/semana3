package com.miguel.authorization.services;

import com.miguel.authorization.dto.UsuarioRequest;
import com.miguel.authorization.dto.UsuarioResponse;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse eliminar(String username);
}
