package com.salygin.ticketservice.api.auth;

import com.salygin.ticketservice.entity.Role;

import java.util.UUID;

public record AuthUserResponse(
        UUID id,
        String email,
        Role role,
        Boolean blocked
) {
}