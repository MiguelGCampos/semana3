package com.miguel.authorization.services;

import com.miguel.authorization.dto.LoginRequest;
import com.miguel.authorization.dto.TokenResponse;

public interface AuthService {

    TokenResponse autenticar(LoginRequest request) throws Exception;
}