package com.agentshield.dto;

import com.agentshield.dto.response.TokenResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TokenResponseTest {

    @Test
    @DisplayName("bearer() sets the Bearer token type and keeps token and lifetime")
    void bearerFactory() {
        TokenResponse response = TokenResponse.bearer("jwt-value", 3600);

        assertEquals("jwt-value", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600, response.expiresIn());
    }

    @Test
    @DisplayName("bearer() responses with equal values are equal")
    void bearerResponsesAreValueObjects() {
        assertEquals(TokenResponse.bearer("t", 60), new TokenResponse("t", "Bearer", 60));
    }
}
