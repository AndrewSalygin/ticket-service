package com.salygin.ticketservice.api.auth;

public record AuthResponse(
        String accessToken,
        String tokenType,
        AuthUserResponse user
) {
}