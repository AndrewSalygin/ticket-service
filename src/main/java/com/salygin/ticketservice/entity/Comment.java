package com.salygin.ticketservice.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class Comment {
    UUID id;
    UUID ticketId;
    UUID authorId;
    String text;
    LocalDateTime createdAt;
}
