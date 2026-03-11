package com.smartfarmer.service;

import com.smartfarmer.dto.AuthResponse;
import com.smartfarmer.dto.LoginRequest;
import com.smartfarmer.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private final FarmerService farmerService;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:admin123}")
    private String adminPassword;

    public AuthService(PasswordEncoder passwordEncoder, JwtUtil jwtUtil, FarmerService farmerService) {
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.farmerService = farmerService;
    }

    public AuthResponse adminLogin(LoginRequest request) {
        String u = request.getUsername() == null ? "" : request.getUsername().trim();
        String p = request.getPassword() == null ? "" : request.getPassword();
        if (!adminUsername.equals(u) || !adminPassword.equals(p)) {
            throw new IllegalArgumentException("invalid credentials");
        }
        String token = jwtUtil.generateToken(u, "ADMIN");
        return new AuthResponse(token, u, "ADMIN");
    }

    public AuthResponse farmerLogin(LoginRequest request) {
        var farmer = farmerService.getByUsernameOrThrow(request.getUsername());
        if (!passwordEncoder.matches(request.getPassword(), farmer.getPasswordHash())) {
            throw new IllegalArgumentException("invalid credentials");
        }
        String token = jwtUtil.generateToken(farmer.getUsername(), "FARMER");
        return new AuthResponse(token, farmer.getUsername(), "FARMER");
    }
}

