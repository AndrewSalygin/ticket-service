package com.salygin.ticketservice.service.validator;

import com.salygin.ticketservice.entity.TicketStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class StatusTransitionValidator {

    private static final Map<TicketStatus, Set<TicketStatus>> transitions = Map.of(
            TicketStatus.NEW, Set.of(TicketStatus.IN_PROGRESS),
            TicketStatus.IN_PROGRESS, Set.of(TicketStatus.DONE),
            TicketStatus.DONE, Set.of(TicketStatus.CLOSED),
            TicketStatus.CLOSED, Set.of()
    );

    public void validate(TicketStatus from, TicketStatus to) {
        if (!transitions.getOrDefault(from, Set.of()).contains(to)) {
            throw new IllegalStateException("Invalid status transition");
        }
    }
}