package com.dk.resumeai.resumebackend.service.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Component
public class HttpGoogleOAuthClient implements GoogleOAuthClient {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<>() {};

    private final WebClient.Builder webClientBuilder;
    private final String clientId;
    private final String clientSecret;
    private final String tokenUri;
    private final String tokenInfoUri;

    public HttpGoogleOAuthClient(WebClient.Builder webClientBuilder,
                                 @Value("${google.oauth.client-id}") String clientId,
                                 @Value("${google.oauth.client-secret}") String clientSecret,
                                 @Value("${google.oauth.token-uri:https://oauth2.googleapis.com/token}") String tokenUri,
                                 @Value("${google.oauth.token-info-uri:https://oauth2.googleapis.com/tokeninfo}") String tokenInfoUri) {
        this.webClientBuilder = webClientBuilder;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.tokenUri = tokenUri;
        this.tokenInfoUri = tokenInfoUri;
    }

    @Override
    public String exchangeCodeForIdToken(String authorizationCode, String redirectUri) {
        if (clientSecret == null || clientSecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Google OAuth client secret is not configured");
        }

        Map<String, Object> payload = webClientBuilder.build()
                .post()
                .uri(tokenUri)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("client_id", clientId)
                        .with("client_secret", clientSecret)
                        .with("code", authorizationCode)
                        .with("redirect_uri", redirectUri)
                        .with("grant_type", "authorization_code"))
                .retrieve()
                .bodyToMono(MAP_TYPE)
                .block();

        if (payload == null || payload.get("id_token") == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Google authorization code exchange failed");
        }

        return payload.get("id_token").toString();
    }

    @Override
    public GoogleTokenInfo verifyIdToken(String idToken) {
        String verifyUrl = UriComponentsBuilder
                .fromUriString(tokenInfoUri)
                .queryParam("id_token", idToken)
                .toUriString();

        Map<String, Object> payload = webClientBuilder.build()
                .get()
                .uri(verifyUrl)
                .retrieve()
                .bodyToMono(MAP_TYPE)
                .block();

        if (payload == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Google token verification failed");
        }

        return new GoogleTokenInfo(
                stringValue(payload.get("aud")),
                stringValue(payload.get("email")),
                booleanValue(payload.get("email_verified")),
                stringValue(payload.get("sub")),
                stringValue(payload.get("name"))
        );
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private boolean booleanValue(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof Boolean b) {
            return b;
        }
        return Boolean.parseBoolean(value.toString());
    }
}
