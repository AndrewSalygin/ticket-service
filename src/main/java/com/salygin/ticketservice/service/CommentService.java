package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Comment;
import com.salygin.ticketservice.repository.CommentRepository;
import com.salygin.ticketservice.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentDao;
    private final TicketRepository ticketDao;
    private final HistoryService historyService;
    private final NotificationService notificationService;
    private final CurrentUserAccessService access;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Comment addComment(UUID ticketId, UUID authorId, String text, UUID actorId) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Comment text required");
        }

        var ticket = ticketDao.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

        access.checkAccess(actorId, ticket.getAuthorId());
        access.checkAccess(actorId, authorId);

        Comment c = new Comment();
        c.setTicketId(ticketId);
        c.setAuthorId(authorId);
        c.setText(text);

        UUID id = commentDao.create(c);
        c.setId(id);

        historyService.record(ticketId, "COMMENT_ADDED", text, actorId);

        if (ticket.getAssigneeId() != null) {
            notificationService.notifyUser(
                    ticket.getAssigneeId(),
                    "New comment on ticket #" + ticketId,
                    actorId
            );
        }

        return c;
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public List<Comment> getComments(UUID ticketId, int limit, int offset, UUID actorId) {
        access.checkAccess(actorId, ticketId);
        return commentDao.findByTicketId(ticketId, limit, offset);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Comment updateComment(UUID commentId, String text, UUID actorId) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Comment text required");
        }

        Comment existing = findCommentOrThrow(commentId);

        access.checkAccess(actorId, existing.getAuthorId());

        existing.setText(text);

        int updated = commentDao.update(existing);

        if (updated == 0) {
            throw new RuntimeException("Optimistic lock failed or comment not found");
        }

        historyService.record(
                existing.getTicketId(),
                "COMMENT_UPDATED",
                text,
                actorId
        );

        return existing;
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void deleteComment(UUID commentId, UUID actorId) {

        Comment existing = findCommentOrThrow(commentId);

        access.checkAccess(actorId, existing.getAuthorId());

        int deleted = commentDao.delete(commentId);

        if (deleted == 0) {
            throw new RuntimeException("Comment not found or already deleted");
        }

        historyService.record(
                existing.getTicketId(),
                "COMMENT_DELETED",
                existing.getText(),
                actorId
        );
    }

    private Comment findCommentOrThrow(UUID commentId) {
        return commentDao.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
    }
}
