package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.TicketHistory;
import com.salygin.ticketservice.repository.HistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    @Mock
    private HistoryRepository historyRepository;

    @Mock
    private CurrentUserAccessService access;

    @InjectMocks
    private HistoryService historyService;

    @Test
    void record_success() {
        UUID ticketId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        historyService.record(ticketId, "CREATED", "Ticket created", actorId);

        ArgumentCaptor<TicketHistory> captor = ArgumentCaptor.forClass(TicketHistory.class);

        verify(access).checkAccess(actorId, ticketId);
        verify(historyRepository).insert(captor.capture());

        TicketHistory saved = captor.getValue();

        assertEquals(ticketId, saved.getTicketId());
        assertEquals("CREATED", saved.getAction());
        assertEquals("Ticket created", saved.getDetails());
    }

    @Test
    void record_accessDenied_doesNotSave() {
        UUID ticketId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        doThrow(new RuntimeException("denied"))
                .when(access)
                .checkAccess(actorId, ticketId);

        assertThrows(RuntimeException.class, () ->
                historyService.record(ticketId, "CREATED", "text", actorId)
        );

        verify(historyRepository, never()).insert(any());
    }

    @Test
    void getHistory_success() {
        UUID ticketId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        List<TicketHistory> expected = List.of(
                new TicketHistory(),
                new TicketHistory()
        );

        when(historyRepository.findByTicketId(ticketId, 20, 0)).thenReturn(expected);

        List<TicketHistory> result = historyService.getHistory(ticketId, 20, 0, actorId);

        assertEquals(2, result.size());

        verify(access).checkAccess(actorId, ticketId);
        verify(historyRepository).findByTicketId(ticketId, 20, 0);
    }

    @Test
    void getHistory_accessDenied_throwsException() {
        UUID ticketId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        doThrow(new RuntimeException("denied"))
                .when(access)
                .checkAccess(actorId, ticketId);

        assertThrows(RuntimeException.class, () ->
                historyService.getHistory(ticketId, 20, 0, actorId)
        );

        verify(historyRepository, never()).findByTicketId(any(), anyInt(), anyInt());
    }
}

