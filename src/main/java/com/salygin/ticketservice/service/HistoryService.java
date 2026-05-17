package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.TicketHistory;
import com.salygin.ticketservice.repository.HistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final HistoryRepository historyRepository;
    private final CurrentUserAccessService access;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void record(UUID ticketId, String action, String details, UUID actorId) {

        access.checkAccess(actorId, ticketId);

        TicketHistory h = new TicketHistory();
        h.setTicketId(ticketId);
        h.setAction(action);
        h.setDetails(details);

        historyRepository.insert(h);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public List<TicketHistory> getHistory(UUID ticketId, int limit, int offset, UUID actorId) {

        access.checkAccess(actorId, ticketId);

        return historyRepository.findByTicketId(ticketId, limit, offset);
    }
}