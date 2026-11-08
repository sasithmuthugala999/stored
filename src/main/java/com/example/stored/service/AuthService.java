package com.example.stored.service;

import com.example.stored.dto.*;
import com.example.stored.exception.ApiException;
import com.example.stored.model.User;
import com.example.stored.repository.UserRepository;
import com.example.stored.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .filter(u -> u.getPassword().equals(request.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new AuthResponse(jwtUtil.generateToken(user.getEmail(),
                user.getRole()),
                user.getFullName(),
                user.getRole());
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        User user = userRepository.save(new User(null, request.getFullName(), request.getEmail(), request.getPassword(), "STAFF"));
        return new AuthResponse(jwtUtil.generateToken(user.getEmail(),
                user.getRole()),
                user.getFullName(),
                user.getRole());
    }
}
