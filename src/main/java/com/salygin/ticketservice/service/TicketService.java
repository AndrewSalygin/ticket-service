package com.salygin.ticketservice.service;

import com.salygin.ticketservice.controller.dto.CreateTicketRequest;
import com.salygin.ticketservice.controller.dto.TicketSearchRequest;
import com.salygin.ticketservice.controller.dto.UpdateTicketRequest;
import com.salygin.ticketservice.entity.Ticket;
import com.salygin.ticketservice.entity.TicketStatus;
import com.salygin.ticketservice.repository.TicketRepository;
import com.salygin.ticketservice.repository.UserRepository;
import com.salygin.ticketservice.service.validator.StatusTransitionValidator;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final StatusTransitionValidator validator;
    private final HistoryService historyService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final CurrentUserAccessService access;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Ticket create(CreateTicketRequest req, UUID actorId) {

        if (req.getTitle() == null || req.getDescription() == null) {
            throw new IllegalArgumentException("Title and description required");
        }

        access.checkAccess(actorId, req.getAuthorId());

        if (!userRepository.existsById(req.getAuthorId())) throw new IllegalArgumentException("Author not found");

        if (req.getAssigneeId() != null && !userRepository.existsById(req.getAssigneeId())) {
            throw new IllegalArgumentException("Assignee not found");
        }

        Ticket t = new Ticket();
        t.setTitle(req.getTitle());
        t.setDescription(req.getDescription());
        t.setStatus(TicketStatus.NEW);
        t.setPriority(req.getPriority());
        t.setAuthorId(req.getAuthorId());
        t.setAssigneeId(req.getAssigneeId());

        UUID id = ticketRepository.create(t);
        t.setId(id);

        historyService.record(id, "CREATED", "Ticket created", actorId);

        return t;
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Ticket getById(UUID id, UUID actorId) {

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

        access.checkAccess(actorId, ticket.getAuthorId());

        return ticket;
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public List<Ticket> search(TicketSearchRequest filter, UUID actorId) {

        if (filter.getAuthorId() != null) {
            access.checkAccess(actorId, filter.getAuthorId());
        }

        if (filter.getAssigneeId() != null) {
            access.checkAccess(actorId, filter.getAssigneeId());
        }

        return ticketRepository.search(
                filter.getStatus() != null ? filter.getStatus().name() : null,
                filter.getPriority() != null ? filter.getPriority().name() : null,
                filter.getAuthorId(),
                filter.getAssigneeId(),
                filter.getFromDate(),
                filter.getToDate(),
                filter.getLimit(),
                filter.getOffset()
        );
    }

    @Retry(name = "ticketRetry", fallbackMethod = "changeStatusFallback")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void changeStatus(UUID id, TicketStatus newStatus, UUID actorId) {

        Ticket t = getById(id, actorId);

        validator.validate(t.getStatus(), newStatus);

        TicketStatus old = t.getStatus();

        t.setStatus(newStatus);

        if (ticketRepository.update(t) == 0) {
            throw new RuntimeException("Optimistic lock failed");
        }

        historyService.record(
                id,
                "STATUS_CHANGED",
                old + " -> " + newStatus,
                actorId
        );

        notificationService.onStatusChanged(
                t.getAssigneeId(),
                id,
                newStatus.name(),
                actorId
        );
    }

    @Retry(name = "ticketRetry", fallbackMethod = "assignFallback")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void assign(UUID id, UUID assigneeId, UUID actorId) {

        Ticket t = getById(id, actorId);

        access.checkAccess(actorId, t.getAuthorId());
        access.checkAccess(actorId, assigneeId);

        if (!userRepository.existsById(assigneeId)) {
            throw new IllegalArgumentException("User not found");
        }

        UUID oldAssignee = t.getAssigneeId();

        t.setAssigneeId(assigneeId);

        if (ticketRepository.update(t) == 0) {
            throw new RuntimeException("Optimistic lock failed");
        }

        historyService.record(
                id,
                "ASSIGNED",
                oldAssignee + " -> " + assigneeId,
                actorId
        );

        notificationService.onAssigned(
                assigneeId,
                id,
                actorId
        );
    }

    @Retry(name = "ticketRetry", fallbackMethod = "updateFallback")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Ticket updateTicket(UUID id, UpdateTicketRequest req, UUID actorId) {

        Ticket t = getById(id, actorId);

        access.checkAccess(actorId, t.getAuthorId());

        if (req.getStatus() != null) {
            validator.validate(t.getStatus(), req.getStatus());
        }

        t.setTitle(req.getTitle());
        t.setDescription(req.getDescription());
        t.setStatus(req.getStatus());
        t.setPriority(req.getPriority());
        t.setAssigneeId(req.getAssigneeId());

        if (req.getAssigneeId() != null) {
            if (!userRepository.existsById(req.getAssigneeId())) {
                throw new IllegalArgumentException("Assignee not found");
            }
            t.setAssigneeId(req.getAssigneeId());
        }

        int updated = ticketRepository.update(t);

        if (updated == 0) {
            throw new RuntimeException("Optimistic lock failed");
        }

        return ticketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found after update"));
    }

    private void changeStatusFallback(UUID id, TicketStatus newStatus, UUID actorId, Throwable ex) {
        throw new RuntimeException("Change status failed after retries: " + ex.getMessage());
    }

    private void assignFallback(UUID id, UUID assigneeId, UUID actorId, Throwable ex) {
        throw new RuntimeException("Assign failed after retries" + ex.getMessage());
    }

    private Ticket updateFallback(UUID id, UpdateTicketRequest req, UUID actorId, Throwable ex) {
        throw new RuntimeException(
                "Update failed after retries: " + ex.getMessage(),
                ex
        );
    }
}