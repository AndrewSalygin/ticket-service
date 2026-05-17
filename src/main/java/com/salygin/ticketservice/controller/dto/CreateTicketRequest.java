package com.salygin.ticketservice.controller.dto;

import com.salygin.ticketservice.entity.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateTicketRequest {

    @NotBlank
    String title;

    @NotBlank
    String description;

    @NotNull
    TicketPriority priority;

    @NotNull
    UUID authorId;

    UUID assigneeId;
}

