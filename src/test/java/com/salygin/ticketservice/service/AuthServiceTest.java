package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Role;
import com.salygin.ticketservice.entity.User;
import com.salygin.ticketservice.repository.UserRepository;
import com.salygin.ticketservice.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtService tokenService;

    @InjectMocks
    private AuthService service;

    private final UUID userId = UUID.randomUUID();

    @Test
    void register_emailExists_throws() {

        when(userRepo.findByEmail("mail"))
                .thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class,
                () -> service.register("mail", "pass", Role.USER));
    }

    @Test
    void register_userNotFoundAfterCreate_throws() {

        when(userRepo.findByEmail(any())).thenReturn(Optional.empty());
        when(encoder.encode(any())).thenReturn("enc");
        when(userRepo.create(any(), any(), any(), any()))
                .thenReturn(userId);
        when(userRepo.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.register("mail", "pass", Role.USER));
    }

    @Test
    void login_userNotFound_throws() {

        when(userRepo.findByEmail("mail"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.login("mail", "pass"));
    }

    @Test
    void login_wrongPassword_throws() {

        User user = new User();
        user.setPassword("encoded");

        when(userRepo.findByEmail(any())).thenReturn(Optional.of(user));
        when(encoder.matches(any(), any())).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.login("mail", "wrong"));
    }

    @Test
    void login_blockedUser_throws() {

        User user = new User();
        user.setPassword("encoded");
        user.setBlocked(true);

        when(userRepo.findByEmail(any())).thenReturn(Optional.of(user));
        when(encoder.matches(any(), any())).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.login("mail", "pass"));
    }
}

