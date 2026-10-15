package com.erp.system.service.impl;

import com.erp.system.payload.response.NotificationResponse;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.entity.NotificationEntity;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.persistence.repository.NotificationRepository;
import com.erp.system.service.notification.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@SpringBootTest
class NotificationServiceImplTest {

    @Autowired
    private NotificationService notificationService;

    @MockBean
    private NotificationRepository notificationRepository;

    @MockBean
    private FollowUpRepository followUpRepository;

    private NotificationEntity notificationEntity;
    private UUID notificationId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        notificationId = UUID.randomUUID();
        userId = UUID.randomUUID();

        notificationEntity = new NotificationEntity();
        notificationEntity.setUuid(notificationId);
        notificationEntity.setUserId(userId);
        notificationEntity.setTitle("Upcoming Follow-Up Reminder (Tomorrow)");
        notificationEntity.setMessage("Reminder: Follow-up for patient John Doe (Session 1) is scheduled for tomorrow.");
        notificationEntity.setType("FOLLOW_UP_REMINDER");
        notificationEntity.setDueDate(LocalDate.now().plusDays(1));
        notificationEntity.setIsRead(false);
        notificationEntity.setActive(true);
        notificationEntity.setIsDelete(false);
    }

    @Test
    void testGetAllNotifications() {
        Mockito.when(notificationRepository.findAllByPagination(eq(userId), eq(false), Mockito.anyInt(), Mockito.anyLong()))
                .thenReturn(Flux.just(notificationEntity));

        Mockito.when(notificationRepository.countByPagination(eq(userId), eq(false)))
                .thenReturn(Mono.just(1L));

        StepVerifier.create(notificationService.getAllNotifications(userId, false, 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<NotificationResponse> list = (List<NotificationResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Upcoming Follow-Up Reminder (Tomorrow)", list.get(0).getTitle());
                })
                .verifyComplete();
    }

    @Test
    void testGetUnreadCount() {
        Mockito.when(notificationRepository.countUnread(userId))
                .thenReturn(Mono.just(3L));

        StepVerifier.create(notificationService.getUnreadCount(userId))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals(3L, response.getResult());
                })
                .verifyComplete();
    }

    @Test
    void testMarkAsRead_Success() {
        Mockito.when(notificationRepository.findById(notificationId))
                .thenReturn(Mono.just(notificationEntity));

        Mockito.when(notificationRepository.save(any(NotificationEntity.class)))
                .thenReturn(Mono.just(notificationEntity));

        StepVerifier.create(notificationService.markAsRead(notificationId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testTriggerFollowUpReminders_CreatesNotificationForTomorrow() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        FollowUpEntity followUp = new FollowUpEntity();
        followUp.setUuid(UUID.randomUUID());
        followUp.setDueDate(tomorrow);
        followUp.setPatientName("Vignesh Kumar");
        followUp.setType("General Follow-up");
        followUp.setDoctorId(userId);
        followUp.setStatus("Pending");

        Mockito.when(followUpRepository.findAllPendingDueOn(tomorrow))
                .thenReturn(Flux.just(followUp));

        Mockito.when(followUpRepository.findAllPendingDueOn(LocalDate.now()))
                .thenReturn(Flux.empty());

        Mockito.when(notificationRepository.existsByReferenceAndDueDate(followUp.getUuid(), "FOLLOW_UP_REMINDER", tomorrow))
                .thenReturn(Mono.just(false));

        Mockito.when(notificationRepository.save(any(NotificationEntity.class)))
                .thenReturn(Mono.just(notificationEntity));

        StepVerifier.create(notificationService.triggerFollowUpReminders())
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();

        Mockito.verify(notificationRepository, Mockito.times(1)).save(any(NotificationEntity.class));
    }
}
