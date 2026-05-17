package com.salygin.ticketservice.service;

import com.salygin.ticketservice.entity.Notification;
import com.salygin.ticketservice.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationDao;

    @Mock
    private CurrentUserAccessService access;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void notifyUser_success() {
        UUID userId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        notificationService.notifyUser(userId, "hello", actorId);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(access).checkAccess(actorId, userId);
        verify(notificationDao).create(captor.capture());

        Notification saved = captor.getValue();

        assertEquals(userId, saved.getUserId());
        assertEquals("hello", saved.getMessage());
        assertFalse(saved.getRead());
    }

    @Test
    void notifyUser_nullUser_doesNothing() {
        UUID actorId = UUID.randomUUID();

        notificationService.notifyUser(null, "msg", actorId);

        verifyNoInteractions(access);
        verifyNoInteractions(notificationDao);
    }

    @Test
    void notifyUser_accessDenied_doesNotSave() {
        UUID userId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        doThrow(new RuntimeException("denied"))
                .when(access)
                .checkAccess(actorId, userId);

        assertThrows(RuntimeException.class, () ->
                notificationService.notifyUser(userId, "msg", actorId)
        );

        verify(notificationDao, never()).create(any());
    }

    @Test
    void onAssigned_callsNotifyUser() {
        NotificationService spyService = Mockito.spy(notificationService);

        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        spyService.onAssigned(userId, ticketId, actorId);

        verify(spyService).notifyUser(
                eq(userId),
                contains("assigned to ticket"),
                eq(actorId)
        );
    }

    @Test
    void onStatusChanged_callsNotifyUser() {
        NotificationService spyService = Mockito.spy(notificationService);

        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        spyService.onStatusChanged(userId, ticketId, "DONE", actorId);

        verify(spyService).notifyUser(
                eq(userId),
                contains("changed status to DONE"),
                eq(actorId)
        );
    }

    @Test
    void getUserNotifications_success() {
        UUID userId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        List<Notification> expected = List.of(
                new Notification(),
                new Notification()
        );

        when(notificationDao.findByUserId(userId, 20, 0)).thenReturn(expected);

        List<Notification> result = notificationService.getUserNotifications(userId, 20, 0, actorId);

        assertEquals(2, result.size());

        verify(access).checkAccess(actorId, userId);
        verify(notificationDao).findByUserId(userId, 20, 0);
    }

    @Test
    void getUserNotifications_accessDenied() {
        UUID userId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        doThrow(new RuntimeException("denied"))
                .when(access)
                .checkAccess(actorId, userId);

        assertThrows(RuntimeException.class, () ->
                notificationService.getUserNotifications(userId, 20, 0, actorId)
        );

        verify(notificationDao, never()).findByUserId(any(), anyInt(), anyInt());
    }
}

