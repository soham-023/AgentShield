package com.agentshield.controller;

import com.agentshield.dto.request.LoginRequest;
import com.agentshield.dto.response.TokenResponse;
import com.agentshield.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * Exchanges a user's email and password for a signed JWT
 * ({@code POST /api/v1/auth/login}), sent afterwards as a bearer token.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Exchange user credentials for a JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Exchanges a user's email and password for a bearer token.
     *
     * @param request the user's email (surrounding whitespace is ignored) and password
     * @return {@code 200 OK} with the token and its lifetime in seconds;
     *         {@code 401} with a generic message if the credentials are wrong
     */
    @PostMapping("/login")
    @Operation(summary = "Log in", description = "Returns a bearer token for the Authorization header")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim(), request.password()));
        String token = jwtService.generateToken(auth.getName());
        return ResponseEntity.ok(TokenResponse.bearer(token,
                TimeUnit.MILLISECONDS.toSeconds(jwtService.getExpirationMs())));
    }
}
