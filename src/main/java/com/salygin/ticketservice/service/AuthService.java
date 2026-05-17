package com.salygin.ticketservice.service;

import com.salygin.ticketservice.api.auth.AuthResponse;
import com.salygin.ticketservice.api.auth.AuthUserResponse;
import com.salygin.ticketservice.entity.Role;
import com.salygin.ticketservice.entity.User;
import com.salygin.ticketservice.repository.UserRepository;
import com.salygin.ticketservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService tokenService;

    public AuthResponse register(String email, String rawPassword, Role role) {

        ensureEmailAvailable(email);

        String hashed = encoder.encode(rawPassword);

        UUID userId = userRepo.create(
                email,
                hashed,
                role.name(),
                false
        );

        User user = fetchUserOrFail(userId);

        return assembleResponse(user);
    }

    public AuthResponse login(String email, String rawPassword) {

        User user = findByEmailOrFail(email);

        validatePassword(rawPassword, user.getPassword());
        checkBlocked(user);

        return assembleResponse(user);
    }

    private void ensureEmailAvailable(String email) {
        if (userRepo.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("User with this email already exists.");
        }
    }

    private User findByEmailOrFail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    private User fetchUserOrFail(UUID id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    private void validatePassword(String raw, String encoded) {
        if (!encoder.matches(raw, encoded)) {
            throw new IllegalArgumentException("Invalid credentials.");
        }
    }

    private void checkBlocked(User user) {
        if (Boolean.TRUE.equals(user.getBlocked())) {
            throw new IllegalArgumentException("User is blocked.");
        }
    }

    private AuthResponse assembleResponse(User user) {
        String token = tokenService.issueToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                mapToDto(user)
        );
    }

    private AuthUserResponse mapToDto(User user) {
        return new AuthUserResponse(
                user.getId(),
                user.getEmail(),
                Role.valueOf(user.getRole()),
                user.getBlocked()
        );
    }
}
