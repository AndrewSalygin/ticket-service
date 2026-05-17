package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.*;
import com.salygin.ticketservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private CurrentUserAccessService access;

    @InjectMocks
    private UserService service;

    private final UUID userId = UUID.randomUUID();
    private final UUID actorId = UUID.randomUUID();

    @Test
    void createUser_success() {

        String email = "test@mail.com";
        String raw = "password";
        String encoded = "encoded";

        when(encoder.encode(raw)).thenReturn(encoded);
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.create(email, encoded, Role.USER.name(), false))
                .thenReturn(userId);

        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        User result = service.createUser(email, raw, Role.USER);

        assertEquals(userId, result.getId());

        verify(userRepository).create(email, encoded, Role.USER.name(), false);
    }

    @Test
    void createUser_emailExists_throws() {

        String email = "test@mail.com";

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class,
                () -> service.createUser(email, "pass", Role.USER));

        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void updateUser_success() {

        User existing = new User();
        existing.setId(userId);
        existing.setBlocked(false);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existing));
        when(encoder.encode("pass")).thenReturn("encoded");

        service.updateUser(
                userId,
                actorId,
                "new@mail.com",
                "pass",
                Role.ADMIN,
                true
        );

        verify(access).checkAccess(actorId, userId);

        verify(userRepository).update(
                eq(userId),
                eq("new@mail.com"),
                eq("encoded"),
                eq(Role.ADMIN.name()),
                eq(true)
        );
    }

    @Test
    void updateUser_nullBlocked_usesExisting() {

        User existing = new User();
        existing.setId(userId);
        existing.setBlocked(true);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existing));
        when(encoder.encode("pass")).thenReturn("encoded");

        service.updateUser(
                userId,
                actorId,
                "mail",
                "pass",
                Role.USER,
                null
        );

        verify(userRepository).update(
                eq(userId),
                any(),
                any(),
                any(),
                eq(true)
        );
    }

    @Test
    void deleteUser_success() {

        when(userRepository.existsById(userId)).thenReturn(true);

        service.deleteUser(userId, actorId);

        verify(access).checkAccess(actorId, userId);
        verify(userRepository).delete(userId);
    }

    @Test
    void deleteUser_notFound_throws() {

        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.deleteUser(userId, actorId));
    }

    @Test
    void getUser_success() {

        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        User result = service.getUser(userId, actorId);

        assertEquals(userId, result.getId());

        verify(access).checkAccess(actorId, userId);
    }

    @Test
    void getAllUsers_success() {

        when(userRepository.findAll(10, 0)).thenReturn(List.of());

        service.getAllUsers(10, 0);

        verify(userRepository).findAll(10, 0);
    }

    @Test
    void blockUser_success() {

        when(userRepository.existsById(userId)).thenReturn(true);

        service.blockUser(userId, actorId);

        verify(userRepository).block(userId);
    }

    @Test
    void blockUser_selfBlock_throws() {

        assertThrows(IllegalArgumentException.class,
                () -> service.blockUser(actorId, actorId));
    }

    @Test
    void blockUser_notFound_throws() {

        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.blockUser(userId, actorId));
    }

    @Test
    void unblockUser_success() {

        when(userRepository.existsById(userId)).thenReturn(true);

        service.unblockUser(userId);

        verify(userRepository).unblock(userId);
    }

    @Test
    void unblockUser_notFound_throws() {

        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.unblockUser(userId));
    }
}

