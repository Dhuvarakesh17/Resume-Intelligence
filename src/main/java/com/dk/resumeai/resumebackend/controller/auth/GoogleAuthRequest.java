package com.dk.resumeai.resumebackend.controller.auth;

/**
 * Accepts either an ID token directly or an authorization code + redirect URI.
 */
public record GoogleAuthRequest(
        String idToken,
        String authorizationCode,
        String redirectUri
) {}
