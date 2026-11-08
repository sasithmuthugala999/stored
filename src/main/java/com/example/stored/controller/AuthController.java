package com.example.stored.controller;

import com.example.stored.dto.*;
import com.example.stored.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin


public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService)
    { this.authService = authService; }



    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request)
    { return authService.login(request); }



    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request)
    { return authService.register(request); }
}
