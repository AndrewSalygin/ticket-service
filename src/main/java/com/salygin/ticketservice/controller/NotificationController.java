package com.salygin.ticketservice.controller;

import com.salygin.ticketservice.entity.Notification;
import com.salygin.ticketservice.security.CurrentUserId;
import com.salygin.ticketservice.service.NotificationService;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Validated
public class NotificationController {

    private final NotificationService notificationService;

    @Resource(name = "controllerExecutor")
    private Executor controllerExecutor;

    @TimeLimiter(name = "http-controller")
    @GetMapping("/{userId}")
    public CompletableFuture<List<Notification>> getUserNotifications(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> notificationService.getUserNotifications(userId, limit, offset, actorId),
                controllerExecutor
        );
    }
}

