package com.agentshield.dto.response;

/** A bearer token and its lifetime in seconds. */
public record TokenResponse(String accessToken, String tokenType, long expiresIn) {

    /**
     * Wraps a JWT as a {@code Bearer} token.
     *
     * @param token the signed JWT
     * @param expiresInSeconds how long the token stays valid, in seconds
     * @return the token response
     */
    public static TokenResponse bearer(String token, long expiresInSeconds) {
        return new TokenResponse(token, "Bearer", expiresInSeconds);
    }
}
