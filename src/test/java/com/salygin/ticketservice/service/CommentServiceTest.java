package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Comment;
import com.salygin.ticketservice.entity.Ticket;
import com.salygin.ticketservice.repository.CommentRepository;
import com.salygin.ticketservice.repository.TicketRepository;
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
class CommentServiceTest {

    @Mock
    private CommentRepository commentDao;

    @Mock
    private TicketRepository ticketDao;

    @Mock
    private HistoryService historyService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private CurrentUserAccessService access;

    @InjectMocks
    private CommentService commentService;

    @Test
    void addComment_success_withAssignee() {
        UUID ticketId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();

        Ticket ticket = new Ticket();
        ticket.setAuthorId(authorId);
        ticket.setAssigneeId(UUID.randomUUID());

        when(ticketDao.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(commentDao.create(any(Comment.class))).thenReturn(commentId);

        Comment result = commentService.addComment(
                ticketId,
                authorId,
                "Hello",
                actorId
        );

        assertNotNull(result);
        assertEquals(commentId, result.getId());
        assertEquals("Hello", result.getText());
        assertEquals(ticketId, result.getTicketId());

        verify(access, times(2)).checkAccess(any(), any());

        verify(historyService).record(eq(ticketId), eq("COMMENT_ADDED"), eq("Hello"), eq(actorId));

        verify(notificationService).notifyUser(
                eq(ticket.getAssigneeId()),
                contains("New comment on ticket"),
                eq(actorId)
        );
    }

    @Test
    void addComment_success_withoutAssignee_noNotification() {
        UUID ticketId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        Ticket ticket = new Ticket();
        ticket.setAuthorId(authorId);
        ticket.setAssigneeId(null);

        when(ticketDao.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(commentDao.create(any(Comment.class))).thenReturn(UUID.randomUUID());

        Comment result = commentService.addComment(
                ticketId,
                authorId,
                "text",
                actorId
        );

        assertNotNull(result);

        verify(notificationService, never()).notifyUser(any(), any(), any());
        verify(historyService).record(eq(ticketId), eq("COMMENT_ADDED"), eq("text"), eq(actorId));
    }

    @Test
    void addComment_emptyText_throwsException() {
        UUID ticketId = UUID.randomUUID();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> commentService.addComment(ticketId, UUID.randomUUID(), " ", UUID.randomUUID())
        );

        assertEquals("Comment text required", ex.getMessage());
    }

    @Test
    void addComment_ticketNotFound_throwsException() {
        UUID ticketId = UUID.randomUUID();

        when(ticketDao.findById(ticketId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> commentService.addComment(ticketId, UUID.randomUUID(), "text", UUID.randomUUID())
        );

        assertEquals("Ticket not found", ex.getMessage());
    }

    @Test
    void getComments_success() {
        UUID ticketId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        List<Comment> comments = List.of(new Comment(), new Comment());

        when(commentDao.findByTicketId(ticketId, 20, 0)).thenReturn(comments);

        List<Comment> result = commentService.getComments(ticketId, 20, 0, actorId);

        assertEquals(2, result.size());

        verify(access).checkAccess(actorId, ticketId);
    }
}

