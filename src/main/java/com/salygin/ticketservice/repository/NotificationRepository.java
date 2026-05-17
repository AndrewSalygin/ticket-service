package com.salygin.ticketservice.repository;

import com.salygin.ticketservice.entity.Notification;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.UUID;

@RegisterBeanMapper(Notification.class)
public interface NotificationRepository {

    @SqlUpdate("""
        INSERT INTO notifications(user_id, message, read, created_at)
        VALUES (:userId, :message, false, now())
    """)
    void create(@BindBean Notification notification);

    @SqlQuery("""
        SELECT * FROM notifications
        WHERE user_id = :userId
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    List<Notification> findByUserId(UUID userId, int limit, int offset);
}
