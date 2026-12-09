package com.vicente.auth.services;

import com.vicente.auth.dto.LoginRequest;
import com.vicente.auth.dto.TokenResponse;

public interface AuthService {
    TokenResponse autenticar(LoginRequest request) throws Exception;
}
