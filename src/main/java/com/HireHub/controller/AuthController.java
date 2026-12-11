package com.HireHub.controller;

import com.HireHub.dto.AuthResponse;
import com.HireHub.dto.LoginRequest;
import com.HireHub.dto.RegisterRequest;
import com.HireHub.entity.User;
import com.HireHub.service.AuthService;
import com.HireHub.service.JwtServices;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtServices jwtServices;

    public AuthController(AuthService authService,
                          JwtServices jwtServices) {
        this.authService = authService;
        this.jwtServices = jwtServices;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        authService.registerUser(request);

        return ResponseEntity.ok("Registration successful!");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request) {

        User user = authService.loginUser(request);

        String token = jwtServices.generateToken(user.getEmail());

        return ResponseEntity.ok(
                new AuthResponse(
                        token,
                        "Login successful!",
                        user.getRole()
                )
        );
    }
}