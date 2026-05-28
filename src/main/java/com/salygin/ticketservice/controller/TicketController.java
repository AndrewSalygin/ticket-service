package com.salygin.ticketservice.controller;

import com.salygin.ticketservice.controller.dto.*;
import com.salygin.ticketservice.entity.Ticket;
import com.salygin.ticketservice.entity.TicketHistory;
import com.salygin.ticketservice.security.CurrentUserId;
import com.salygin.ticketservice.service.HistoryService;
import com.salygin.ticketservice.service.TicketService;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
@Validated
public class TicketController {

    private final TicketService ticketService;
    private final HistoryService historyService;

    @Resource(name = "controllerExecutor")
    private Executor controllerExecutor;

    @TimeLimiter(name = "http-controller")
    @PostMapping
    public CompletableFuture<Ticket> create(
            @RequestBody @Valid CreateTicketRequest req,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> ticketService.create(req, actorId),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @GetMapping("/{id}")
    public CompletableFuture<Ticket> getById(
            @PathVariable UUID id,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> ticketService.getById(id, actorId),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @GetMapping
    public CompletableFuture<List<Ticket>> search(
            @ModelAttribute TicketSearchRequest filter,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> ticketService.search(filter, actorId),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @PatchMapping("/{id}/status")
    public CompletableFuture<Void> changeStatus(
            @PathVariable UUID id,
            @RequestBody @Valid ChangeStatusRequest req,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(() -> {
            ticketService.changeStatus(id, req.getStatus(), actorId);
            return null;
        }, controllerExecutor);
    }

    @TimeLimiter(name = "http-controller")
    @PatchMapping("/{id}/assign")
    public CompletableFuture<Void> assign(
            @PathVariable UUID id,
            @RequestBody @Valid AssignRequest req,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(() -> {
            ticketService.assign(id, req.getAssigneeId(), actorId);
            return null;
        }, controllerExecutor);
    }

    @TimeLimiter(name = "http-controller")
    @GetMapping("/{id}/history")
    public CompletableFuture<List<TicketHistory>> history(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> historyService.getHistory(id, limit, offset, actorId),
                controllerExecutor
        );
    }

    @TimeLimiter(name = "http-controller")
    @PatchMapping("/{id}")
    public CompletableFuture<Ticket> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateTicketRequest updateTicketRequest,
            @CurrentUserId UUID actorId
    ) {
        return CompletableFuture.supplyAsync(
                () -> ticketService.updateTicket(id, updateTicketRequest, actorId),
                controllerExecutor
        );
    }
}


