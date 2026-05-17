package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Notification;
import com.salygin.ticketservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationDao;
    private final CurrentUserAccessService access;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void notifyUser(UUID userId, String message, UUID actorId) {

        if (userId == null) return;

        access.checkAccess(actorId, userId);

        Notification n = new Notification();
        n.setUserId(userId);
        n.setMessage(message);
        n.setRead(false);

        notificationDao.create(n);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void onAssigned(UUID userId, UUID ticketId, UUID actorId) {
        notifyUser(userId, "You were assigned to ticket #" + ticketId, actorId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public void onStatusChanged(UUID userId, UUID ticketId, String status, UUID actorId) {
        notifyUser(userId, "Ticket #" + ticketId + " changed status to " + status, actorId);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public List<Notification> getUserNotifications(UUID userId, int limit, int offset, UUID actorId) {

        access.checkAccess(actorId, userId);

        return notificationDao.findByUserId(userId, limit, offset);
    }
}