package com.salygin.ticketservice.repository;

import com.salygin.ticketservice.entity.TicketHistory;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.UUID;

@RegisterBeanMapper(TicketHistory.class)
public interface HistoryRepository {

    @SqlUpdate("""
        INSERT INTO ticket_history(ticket_id, action, details, created_at)
        VALUES (:ticketId, :action, :details, now())
    """)
    void insert(@BindBean TicketHistory history);

    @SqlQuery("""
        SELECT * FROM ticket_history
        WHERE ticket_id = :ticketId
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    List<TicketHistory> findByTicketId(UUID ticketId, int limit, int offset);
}
