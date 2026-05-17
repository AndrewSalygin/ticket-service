package com.salygin.ticketservice.controller.dto;

import com.salygin.ticketservice.entity.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeStatusRequest {

    @NotNull
    TicketStatus status;
}
