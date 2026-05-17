package com.salygin.ticketservice.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TicketHistory {
    UUID id;
    UUID ticketId;
    String action;
    String details;
    LocalDateTime createdAt;
}
