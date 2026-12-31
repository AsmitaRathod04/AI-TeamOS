package com.asmita.teamos.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import jakarta.validation.Valid;

import com.asmita.teamos.dto.LoginRequest;
import com.asmita.teamos.dto.LoginResponse;
import com.asmita.teamos.dto.RegisterRequest;
import com.asmita.teamos.entity.User;
import com.asmita.teamos.service.UserService;
import com.asmita.teamos.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(
            UserService userService,
            JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request) {

        User user = userService.registerUser(
                request.getFullName(),
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully! ID: " + user.getId());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        boolean isValid = userService.loginUser(
                request.getEmail(),
                request.getPassword()
        );

        if (!isValid) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password!"
            );
        }

        String token = jwtService.generateToken(request.getEmail());

        LoginResponse response = new LoginResponse(
                "Login successful!",
                token
        );

        return ResponseEntity.ok(response);
    }
}