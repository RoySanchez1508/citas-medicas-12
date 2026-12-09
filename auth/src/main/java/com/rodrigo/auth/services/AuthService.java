package com.rodrigo.auth.services;

import com.rodrigo.auth.dto.LoginRequest;
import com.rodrigo.auth.dto.TokenResponse;

public interface AuthService {

    TokenResponse autenticar(LoginRequest request) throws Exception;
}
