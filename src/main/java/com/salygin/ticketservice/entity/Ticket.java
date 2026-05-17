package com.salygin.ticketservice.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class Ticket {
    UUID id;
    String title;
    String description;
    TicketStatus status;
    TicketPriority priority;
    UUID authorId;
    UUID assigneeId;
    Long version;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}