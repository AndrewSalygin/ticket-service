package com.salygin.ticketservice.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class Notification {
    UUID id;
    UUID userId;
    String message;
    Boolean read;
    LocalDateTime createdAt;
}
