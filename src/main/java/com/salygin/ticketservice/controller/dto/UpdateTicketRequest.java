package com.salygin.ticketservice.controller.dto;

import com.salygin.ticketservice.entity.TicketPriority;
import com.salygin.ticketservice.entity.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateTicketRequest {
    private String title;
    private String description;
    private TicketStatus status;
    private TicketPriority priority;
    private UUID authorId;
    private UUID assigneeId;
}