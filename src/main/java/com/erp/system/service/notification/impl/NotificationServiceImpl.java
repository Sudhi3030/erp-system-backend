package com.erp.system.service.notification.impl;

import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.NotificationMapper;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.NotificationEntity;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.persistence.repository.NotificationRepository;
import com.erp.system.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final FollowUpRepository followUpRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public Mono<ApiGetResponse> getAllNotifications(UUID userId, boolean unreadOnly, int page, int size) {
        int limit = size;
        long offset = (long) page * size;

        return notificationRepository.findAllByPagination(userId, unreadOnly, limit, offset)
                .map(notificationMapper::toResponse)
                .collectList()
                .flatMap(notifications -> notificationRepository.countByPagination(userId, unreadOnly)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(notifications);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(notifications.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getUnreadCount(UUID userId) {
        return notificationRepository.countUnread(userId)
                .map(count -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(count);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> markAsRead(UUID id) {
        return notificationRepository.findById(id)
                .filter(n -> !n.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Notification not found")))
                .flatMap(notification -> {
                    notification.setIsRead(true);
                    notification.setModifiedAt(LocalDateTime.now());
                    return notificationRepository.save(notification);
                })
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> markAllAsRead(UUID userId) {
        return notificationRepository.markAllAsRead(userId, LocalDateTime.now())
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> triggerFollowUpReminders() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        log.info("Checking follow-up reminders for today ({}) and tomorrow ({})", today, tomorrow);

        // Fetch pending follow-ups due today or tomorrow
        return Flux.concat(
                followUpRepository.findAllPendingDueOn(tomorrow),
                followUpRepository.findAllPendingDueOn(today)
        )
        .flatMap(followUp ->
            notificationRepository.existsByReferenceAndDueDate(followUp.getUuid(), "FOLLOW_UP_REMINDER", followUp.getDueDate())
                    .flatMap(exists -> {
                        if (Boolean.TRUE.equals(exists)) {
                            return Mono.empty();
                        }
                        boolean isTomorrow = followUp.getDueDate().isEqual(tomorrow);
                        String title = isTomorrow ? "Upcoming Follow-Up Reminder (Tomorrow)" : "Follow-Up Due Today";
                        String timing = isTomorrow ? "is scheduled for tomorrow (" + followUp.getDueDate() + ")" : "is due today (" + followUp.getDueDate() + ")";
                        String typeStr = followUp.getType() != null ? followUp.getType() : "Follow-up";
                        String message = String.format("Reminder: Follow-up for patient %s (%s) %s.",
                                followUp.getPatientName(), typeStr, timing);

                        NotificationEntity notification = new NotificationEntity();
                        notification.setUuid(UUID.randomUUID());
                        notification.setUserId(followUp.getDoctorId());
                        notification.setTitle(title);
                        notification.setMessage(message);
                        notification.setType("FOLLOW_UP_REMINDER");
                        notification.setReferenceId(followUp.getUuid());
                        notification.setDueDate(followUp.getDueDate());
                        notification.setIsRead(false);
                        notification.setActive(true);
                        notification.setIsDelete(false);
                        notification.setCreatedAt(LocalDateTime.now());
                        notification.setModifiedAt(LocalDateTime.now());

                        log.info("Creating notification: {}", message);
                        return notificationRepository.save(notification);
                    })
        )
        .then(Mono.just(new ApiResponse()));
    }

    // Automatically check and generate notifications every hour
    @Scheduled(cron = "0 0 * * * *")
    public void scheduledReminderCheck() {
        log.info("Running scheduled follow-up reminder check...");
        triggerFollowUpReminders().subscribe(
                res -> log.info("Scheduled reminder check completed successfully."),
                err -> log.error("Error during scheduled reminder check: {}", err.getMessage(), err)
        );
    }
}
