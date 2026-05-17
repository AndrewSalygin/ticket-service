package com.salygin.ticketservice.controller.dto;

import com.salygin.ticketservice.entity.TicketPriority;
import com.salygin.ticketservice.entity.TicketStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TicketSearchRequest {
    TicketStatus status;
    TicketPriority priority;
    UUID authorId;
    UUID assigneeId;
    LocalDateTime fromDate;
    LocalDateTime toDate;
    Integer limit;
    Integer offset;
}

