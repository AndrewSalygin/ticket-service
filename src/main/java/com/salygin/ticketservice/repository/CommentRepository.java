package com.salygin.ticketservice.repository;

import com.salygin.ticketservice.entity.Comment;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RegisterBeanMapper(Comment.class)
public interface CommentRepository {

    @SqlUpdate("""
        INSERT INTO comments(ticket_id, author_id, text, created_at)
        VALUES (:ticketId, :authorId, :text, now())
    """)
    @GetGeneratedKeys
    UUID create(@BindBean Comment comment);

    @SqlQuery("SELECT * FROM comments WHERE ticket_id = :ticketId LIMIT :limit OFFSET :offset")
    List<Comment> findByTicketId(@Bind("ticketId") UUID ticketId, @Bind("limit") int limit, @Bind("offset") int offset);

    @SqlQuery("SELECT * FROM comments WHERE id = :id")
    Optional<Comment> findById(@Bind("id") UUID id);

    @SqlUpdate("""
        UPDATE comments
        SET text = :text
        WHERE id = :id
    """)
    int update(@BindBean Comment comment);

    @SqlUpdate("""
        DELETE FROM comments
        WHERE id = :id
    """)
    int delete(@Bind("id") UUID id);
}
