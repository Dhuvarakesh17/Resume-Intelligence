package com.dk.resumeai.resumebackend.service.auth;

public record GoogleTokenInfo(
        String audience,
        String email,
        boolean emailVerified,
        String subject,
        String name
) {}
