package com.shopnest.service;

import com.shopnest.dto.JwtResponse;
import com.shopnest.dto.LoginRequest;
import com.shopnest.dto.RegisterRequest;

public interface AuthService {
    JwtResponse register(RegisterRequest request);
    JwtResponse login(LoginRequest request);
}
