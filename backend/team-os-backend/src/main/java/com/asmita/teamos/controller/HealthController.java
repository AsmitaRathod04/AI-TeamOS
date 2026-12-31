package com.asmita.teamos.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public String healthCheck() {
        return "AI-TeamOS Backend is Running Successfully!";
    }

    @GetMapping("/api/protected")
    public String protectedEndpoint() {
        return "JWT Authentication Successful! Welcome to AI-TeamOS.";
    }
}