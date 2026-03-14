package com.dk.resumeai.resumebackend.service.auth;

public interface GoogleOAuthClient {

    String exchangeCodeForIdToken(String authorizationCode, String redirectUri);

    GoogleTokenInfo verifyIdToken(String idToken);
}
