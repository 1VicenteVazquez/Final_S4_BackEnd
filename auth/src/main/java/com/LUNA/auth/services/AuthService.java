package com.LUNA.auth.services;

import com.LUNA.auth.dto.LoginRequest;
import com.LUNA.auth.dto.TokenResponse;

public interface AuthService {
    TokenResponse autenticar(LoginRequest request) throws Exception;
}
