package com.salygin.ticketservice.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AssignRequest {

    @NotNull
    UUID assigneeId;
}
