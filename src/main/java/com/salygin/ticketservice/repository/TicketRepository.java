package com.salygin.ticketservice.repository;

import com.salygin.ticketservice.entity.Ticket;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RegisterBeanMapper(Ticket.class)
public interface TicketRepository {

    @SqlUpdate("""
        INSERT INTO tickets(title, description, status, priority, author_id, assignee_id, version)
        VALUES (:title, :description, :status, :priority, :authorId, :assigneeId, 0)
    """)
    @GetGeneratedKeys
    UUID create(@BindBean Ticket ticket);

    @SqlQuery("SELECT * FROM tickets WHERE id = :id")
    Optional<Ticket> findById(UUID id);

    @SqlQuery("""
        SELECT * FROM tickets
        WHERE status = COALESCE(:status, status)
          AND priority = COALESCE(:priority, priority)
          AND author_id = COALESCE(:authorId, author_id)
          AND assignee_id = COALESCE(:assigneeId, assignee_id)
          AND created_at >= COALESCE(:fromDate, created_at)
          AND created_at <= COALESCE(:toDate, created_at)
        LIMIT :limit OFFSET :offset
    """)
    List<Ticket> search(
            @Bind("status") String status,
            @Bind("priority") String priority,
            @Bind("authorId") UUID authorId,
            @Bind("assigneeId") UUID assigneeId,
            @Bind("fromDate") LocalDateTime fromDate,
            @Bind("toDate") LocalDateTime toDate,
            @Bind("limit") int limit,
            @Bind("offset") int offset
    );

    @SqlUpdate("""
    UPDATE tickets
    SET title = COALESCE(:title, title),
        description = COALESCE(:description, description),
        status = COALESCE(:status, status),
        priority = COALESCE(:priority, priority),
        assignee_id = COALESCE(:assigneeId, assignee_id),
        version = version + 1,
        updated_at = now()
    WHERE id = :id AND version = :version
    """)
    int update(@BindBean Ticket ticket);
}