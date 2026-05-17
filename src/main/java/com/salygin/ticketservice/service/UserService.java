package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Role;
import com.salygin.ticketservice.entity.User;
import com.salygin.ticketservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final CurrentUserAccessService access;

    public User createUser(String email, String rawPassword, Role role) {

        String encoded = encoder.encode(rawPassword);

        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        UUID id = userRepository.create(
                email,
                encoded,
                role.name(),
                false
        );

        return loadUser(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public User updateUser(UUID userId,
                           UUID actorId,
                           String email,
                           String rawPassword,
                           Role role,
                           Boolean blocked) {

        access.checkAccess(actorId, userId);

        User current = loadUser(userId);

        String encoded = encoder.encode(rawPassword);

        userRepository.update(
                userId,
                email,
                encoded,
                role.name(),
                blocked != null ? blocked : current.getBlocked()
        );

        return loadUser(userId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void deleteUser(UUID userId, UUID actorId) {

        access.checkAccess(actorId, userId);
        ensureUserExists(userId);

        userRepository.delete(userId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public User getUser(UUID userId, UUID actorId) {

        access.checkAccess(actorId, userId);
        return loadUser(userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers(int limit, int offset) {
        return userRepository.findAll(limit, offset);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void blockUser(UUID userId, UUID actorId) {

        if (userId.equals(actorId)) {
            throw new IllegalArgumentException("Admin cannot block himself.");
        }

        ensureUserExists(userId);
        userRepository.block(userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void unblockUser(UUID userId) {
        ensureUserExists(userId);
        userRepository.unblock(userId);
    }

    private User loadUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    private void ensureUserExists(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found.");
        }
    }
}
