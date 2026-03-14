package com.dk.resumeai.resumebackend.controller.auth;

public record LoginRequest(
        String email,
        String password
) {}
