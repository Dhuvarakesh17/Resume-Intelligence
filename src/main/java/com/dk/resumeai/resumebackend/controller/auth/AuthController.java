package com.dk.resumeai.resumebackend.controller.auth;

import com.dk.resumeai.resumebackend.model.dto.RegisterRequest;
import com.dk.resumeai.resumebackend.model.entity.User;
import com.dk.resumeai.resumebackend.repository.UserRepository;
import com.dk.resumeai.resumebackend.security.JwtService;
import com.dk.resumeai.resumebackend.service.auth.GoogleOAuthService;
import com.dk.resumeai.resumebackend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final GoogleOAuthService googleOAuthService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UserRepository userRepository,
                          UserService userService,
                          GoogleOAuthService googleOAuthService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.userService = userService;
        this.googleOAuthService = googleOAuthService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        userService.register(request);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository
                .findByEmail(request.email())
                .orElseThrow();

        String token = jwtService.generateToken(user);
        return Map.of("token", token);
    }

    @PostMapping("/google")
    public Map<String, String> googleLogin(@RequestBody GoogleAuthRequest request) {
        User user = googleOAuthService.authenticate(request);
        String token = jwtService.generateToken(user);
        return Map.of("token", token);
    }
}
