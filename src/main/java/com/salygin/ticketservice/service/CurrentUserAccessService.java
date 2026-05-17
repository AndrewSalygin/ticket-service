package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Role;
import com.salygin.ticketservice.entity.User;
import com.salygin.ticketservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrentUserAccessService {

    private final UserRepository userRepo;

    public User getExistingUser(UUID id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    public boolean isAdmin(UUID id) {
        return Role.ADMIN.name().equals(extractRole(id));
    }

    public void checkAccess(UUID actorId, UUID ownerId) {

        boolean isOwner = actorId.equals(ownerId);
        boolean hasAdminRights = isAdmin(actorId);

        if (!(isOwner || hasAdminRights)) {
            throw new IllegalArgumentException("Access denied.");
        }
    }

    private String extractRole(UUID userId) {
        User user = getExistingUser(userId);
        return user.getRole();
    }
}
