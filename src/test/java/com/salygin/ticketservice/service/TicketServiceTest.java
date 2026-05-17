package com.salygin.ticketservice.service;

import com.salygin.ticketservice.controller.dto.CreateTicketRequest;
import com.salygin.ticketservice.controller.dto.TicketSearchRequest;
import com.salygin.ticketservice.entity.Ticket;
import com.salygin.ticketservice.entity.TicketPriority;
import com.salygin.ticketservice.entity.TicketStatus;
import com.salygin.ticketservice.repository.TicketRepository;
import com.salygin.ticketservice.repository.UserRepository;
import com.salygin.ticketservice.service.validator.StatusTransitionValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private StatusTransitionValidator validator;

    @Mock
    private HistoryService historyService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserAccessService access;

    @InjectMocks
    private TicketService service;

    private final UUID actorId = UUID.randomUUID();
    private final UUID authorId = UUID.randomUUID();
    private final UUID assigneeId = UUID.randomUUID();
    private final UUID ticketId = UUID.randomUUID();

    @Test
    void create_success() {

        CreateTicketRequest req = new CreateTicketRequest();
        req.setTitle("title");
        req.setDescription("desc");
        req.setPriority(TicketPriority.LOW);
        req.setAuthorId(authorId);
        req.setAssigneeId(assigneeId);

        when(userRepository.existsById(authorId)).thenReturn(true);
        when(userRepository.existsById(assigneeId)).thenReturn(true);
        when(ticketRepository.create(any())).thenReturn(ticketId);

        Ticket result = service.create(req, actorId);

        assertEquals(ticketId, result.getId());

        verify(access).checkAccess(actorId, authorId);
        verify(userRepository).existsById(authorId);
        verify(userRepository).existsById(assigneeId);
        verify(ticketRepository).create(any(Ticket.class));
        verify(historyService).record(eq(ticketId), eq("CREATED"), anyString(), eq(actorId));
    }

    @Test
    void create_authorNotFound_throws() {

        CreateTicketRequest req = new CreateTicketRequest();
        req.setTitle("t");
        req.setDescription("d");
        req.setAuthorId(authorId);

        when(userRepository.existsById(authorId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.create(req, actorId));

        verifyNoInteractions(ticketRepository);
    }

    @Test
    void getById_success() {

        Ticket t = new Ticket();
        t.setId(ticketId);
        t.setAuthorId(authorId);

        when(ticketRepository.findById(ticketId))
                .thenReturn(Optional.of(t));

        Ticket result = service.getById(ticketId, actorId);

        assertEquals(ticketId, result.getId());

        verify(access).checkAccess(actorId, authorId);
    }

    @Test
    void getById_notFound() {

        when(ticketRepository.findById(ticketId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.getById(ticketId, actorId));
    }

    @Test
    void search_withFilters_callsAccess() {

        TicketSearchRequest filter = new TicketSearchRequest();
        filter.setAuthorId(authorId);
        filter.setAssigneeId(assigneeId);
        filter.setLimit(20);
        filter.setOffset(0);

        when(ticketRepository.search(any(), any(), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of());

        service.search(filter, actorId);

        verify(access).checkAccess(actorId, authorId);
        verify(access).checkAccess(actorId, assigneeId);
    }

    @Test
    void changeStatus_success() {

        Ticket t = new Ticket();
        t.setId(ticketId);
        t.setAuthorId(authorId);
        t.setStatus(TicketStatus.NEW);
        t.setAssigneeId(assigneeId);

        when(ticketRepository.findById(ticketId))
                .thenReturn(Optional.of(t));

        when(ticketRepository.update(any())).thenReturn(1);

        service.changeStatus(ticketId, TicketStatus.DONE, actorId);

        verify(validator).validate(TicketStatus.NEW, TicketStatus.DONE);
        verify(ticketRepository).update(any());
        verify(historyService).record(eq(ticketId), eq("STATUS_CHANGED"), anyString(), eq(actorId));
        verify(notificationService)
                .onStatusChanged(eq(assigneeId), eq(ticketId), eq("DONE"), eq(actorId));
    }

    @Test
    void assign_success() {

        Ticket t = new Ticket();
        t.setId(ticketId);
        t.setAuthorId(authorId);
        t.setAssigneeId(null);

        when(ticketRepository.findById(ticketId))
                .thenReturn(Optional.of(t));

        when(userRepository.existsById(assigneeId)).thenReturn(true);
        when(ticketRepository.update(any())).thenReturn(1);

        service.assign(ticketId, assigneeId, actorId);

        verify(access, times(3)).checkAccess(any(), any());

        verify(userRepository).existsById(assigneeId);

        verify(ticketRepository).update(any());
        verify(historyService).record(eq(ticketId), eq("ASSIGNED"), anyString(), eq(actorId));
        verify(notificationService).onAssigned(eq(assigneeId), eq(ticketId), eq(actorId));
    }

    @Test
    void assign_userNotFound_throws() {

        Ticket t = new Ticket();
        t.setId(ticketId);
        t.setAuthorId(authorId);

        when(ticketRepository.findById(ticketId))
                .thenReturn(Optional.of(t));

        when(userRepository.existsById(assigneeId)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.assign(ticketId, assigneeId, actorId));
    }
}

