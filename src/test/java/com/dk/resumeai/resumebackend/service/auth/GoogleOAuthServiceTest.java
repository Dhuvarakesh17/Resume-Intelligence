package com.dk.resumeai.resumebackend.service.auth;

import com.dk.resumeai.resumebackend.controller.auth.GoogleAuthRequest;
import com.dk.resumeai.resumebackend.model.entity.User;
import com.dk.resumeai.resumebackend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoogleOAuthServiceTest {

    @Mock
    private GoogleOAuthClient googleOAuthClient;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private GoogleOAuthService googleOAuthService;

    @BeforeEach
    void setUp() {
        googleOAuthService = new GoogleOAuthService(
                googleOAuthClient,
                userRepository,
                passwordEncoder,
                "google-client-id"
        );
    }

    @Test
    void shouldCreateNewUserFromIdToken() {
        GoogleAuthRequest request = new GoogleAuthRequest("id-token", null, null);
        GoogleTokenInfo tokenInfo = new GoogleTokenInfo(
                "google-client-id", "new@user.com", true, "sub-1", "New User");

        when(googleOAuthClient.verifyIdToken("id-token")).thenReturn(tokenInfo);
        when(userRepository.findByEmail("new@user.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = googleOAuthService.authenticate(request);

        assertEquals("new@user.com", user.getEmail());
        assertEquals("New User", user.getName());
        assertEquals("USER", user.getRole());
        assertEquals("encoded-password", user.getPassword());
        verify(googleOAuthClient, never()).exchangeCodeForIdToken(any(), any());
    }

    @Test
    void shouldUseAuthorizationCodeFlowAndReturnExistingUser() {
        GoogleAuthRequest request = new GoogleAuthRequest(null, "auth-code", "http://localhost:3000/callback");
        User existing = new User();
        existing.setEmail("existing@user.com");
        existing.setRole("USER");
        existing.setPassword("password");

        when(googleOAuthClient.exchangeCodeForIdToken("auth-code", "http://localhost:3000/callback"))
                .thenReturn("id-token-from-code");
        when(googleOAuthClient.verifyIdToken("id-token-from-code"))
                .thenReturn(new GoogleTokenInfo("google-client-id", "existing@user.com", true, "sub-2", "Existing"));
        when(userRepository.findByEmail("existing@user.com")).thenReturn(Optional.of(existing));

        User user = googleOAuthService.authenticate(request);

        assertEquals("existing@user.com", user.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectTokenWithDifferentAudience() {
        when(googleOAuthClient.verifyIdToken("id-token"))
                .thenReturn(new GoogleTokenInfo("another-client", "user@test.com", true, "sub-3", "User"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> googleOAuthService.authenticate(new GoogleAuthRequest("id-token", null, null)));

        assertEquals(401, exception.getStatusCode().value());
    }
}
