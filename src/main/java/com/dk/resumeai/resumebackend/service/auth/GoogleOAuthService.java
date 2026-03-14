package com.dk.resumeai.resumebackend.service.auth;

import com.dk.resumeai.resumebackend.controller.auth.GoogleAuthRequest;
import com.dk.resumeai.resumebackend.model.entity.User;
import com.dk.resumeai.resumebackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class GoogleOAuthService {

    private final GoogleOAuthClient googleOAuthClient;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String clientId;

    public GoogleOAuthService(GoogleOAuthClient googleOAuthClient,
                              UserRepository userRepository,
                              PasswordEncoder passwordEncoder,
                              @Value("${google.oauth.client-id}") String clientId) {
        this.googleOAuthClient = googleOAuthClient;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.clientId = clientId;
    }

    public User authenticate(GoogleAuthRequest request) {
        if (isBlank(clientId)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Google OAuth is not configured on the server");
        }

        String idToken = request.idToken();

        if (isBlank(idToken)) {
            if (isBlank(request.authorizationCode())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Provide either idToken or authorizationCode");
            }
            if (isBlank(request.redirectUri())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "redirectUri is required when using authorizationCode");
            }
            idToken = googleOAuthClient.exchangeCodeForIdToken(request.authorizationCode(), request.redirectUri());
        }

        GoogleTokenInfo tokenInfo = googleOAuthClient.verifyIdToken(idToken);
        validateTokenInfo(tokenInfo);

        return userRepository.findByEmail(tokenInfo.email())
                .orElseGet(() -> createGoogleUser(tokenInfo));
    }

    private void validateTokenInfo(GoogleTokenInfo tokenInfo) {
        if (!clientId.equals(tokenInfo.audience())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Google token audience does not match configured client");
        }
        if (isBlank(tokenInfo.email()) || !tokenInfo.emailVerified()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Google account email is not verified");
        }
    }

    private User createGoogleUser(GoogleTokenInfo tokenInfo) {
        User user = new User();
        user.setEmail(tokenInfo.email());
        user.setName(tokenInfo.name());
        user.setRole("USER");
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        return userRepository.save(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
