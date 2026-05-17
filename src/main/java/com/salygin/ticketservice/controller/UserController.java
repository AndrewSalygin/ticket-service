package com.salygin.ticketservice.controller;

import com.salygin.ticketservice.entity.Role;
import com.salygin.ticketservice.entity.User;
import com.salygin.ticketservice.security.CurrentUserId;
import com.salygin.ticketservice.service.UserService;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @Resource(name = "controllerExecutor")
    private Executor controllerExecutor;

    @TimeLimiter(name = "http-controller")
    @PostMapping
    public CompletableFuture<User> create(
            @RequestParam @NotBlank @Email String email,
            @RequestParam @NotBlank @Size(min = 8, max = 72) String password,
            @RequestParam Role role
    ) {
        return CompletableFuture.supplyAsync(
                () -> userService.createUser(email, password, role),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @GetMapping("/{id}")
    public CompletableFuture<User> getById(
            @PathVariable UUID id,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> userService.getUser(id, actorId),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @GetMapping
    public CompletableFuture<List<User>> getAll(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        return CompletableFuture.supplyAsync(
                () -> userService.getAllUsers(limit, offset),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @PutMapping("/{id}")
    public CompletableFuture<User> update(
            @PathVariable UUID id,
            @CurrentUserId UUID actorId,
            @RequestParam @NotBlank @Email String email,
            @RequestParam @NotBlank @Size(min = 8, max = 72) String password,
            @RequestParam Role role,
            @RequestParam(required = false) Boolean blocked
    ) {
        return CompletableFuture.supplyAsync(
                () -> userService.updateUser(id, actorId, email, password, role, blocked),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @DeleteMapping("/{id}")
    public CompletableFuture<Void> delete(
            @PathVariable UUID id,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(() -> {
            userService.deleteUser(id, actorId);
            return null;
        }, controllerExecutor);
    }

    @TimeLimiter(name = "http-controller")
    @PostMapping("/{id}/block")
    public CompletableFuture<Void> block(
            @PathVariable UUID id,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(() -> {
            userService.blockUser(id, actorId);
            return null;
        }, controllerExecutor);
    }

    @TimeLimiter(name = "http-controller")
    @PostMapping("/{id}/unblock")
    public CompletableFuture<Void> unblock(@PathVariable UUID id) {
        return CompletableFuture.supplyAsync(() -> {
            userService.unblockUser(id);
            return null;
        }, controllerExecutor);
    }
}

