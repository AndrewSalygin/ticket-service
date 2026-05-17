package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Role;
import com.salygin.ticketservice.entity.User;
import com.salygin.ticketservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrentUserAccessServiceTest {

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private CurrentUserAccessService service;

    private final UUID actorId = UUID.randomUUID();
    private final UUID ownerId = UUID.randomUUID();

    @Test
    void getExistingUser_success() {

        User user = new User();
        user.setId(actorId);

        when(userRepo.findById(actorId)).thenReturn(Optional.of(user));

        User result = service.getExistingUser(actorId);

        assertEquals(actorId, result.getId());
    }

    @Test
    void getExistingUser_notFound() {

        when(userRepo.findById(actorId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.getExistingUser(actorId));
    }

    @Test
    void isAdmin_true() {

        User user = new User();
        user.setId(actorId);
        user.setRole(Role.ADMIN.name());

        when(userRepo.findById(actorId)).thenReturn(Optional.of(user));

        assertTrue(service.isAdmin(actorId));
    }

    @Test
    void isAdmin_false() {

        User user = new User();
        user.setId(actorId);
        user.setRole(Role.USER.name());

        when(userRepo.findById(actorId)).thenReturn(Optional.of(user));

        assertFalse(service.isAdmin(actorId));
    }

    @Test
    void checkAccess_admin_success() {

        User admin = new User();
        admin.setId(actorId);
        admin.setRole(Role.ADMIN.name());

        when(userRepo.findById(actorId)).thenReturn(Optional.of(admin));

        service.checkAccess(actorId, ownerId);

        verify(userRepo).findById(actorId);
    }

    @Test
    void checkAccess_denied_throws() {

        User user = new User();
        user.setId(actorId);
        user.setRole(Role.USER.name());

        when(userRepo.findById(actorId)).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class,
                () -> service.checkAccess(actorId, ownerId));
    }

    @Test
    void checkAccess_actorNotFound_throws() {

        when(userRepo.findById(actorId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.checkAccess(actorId, ownerId));
    }
}

