package com.erp.system.service.notification;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface NotificationService {

    Mono<ApiGetResponse> getAllNotifications(UUID userId, boolean unreadOnly, int page, int size);

    Mono<ApiGetResponse> getUnreadCount(UUID userId);

    Mono<ApiResponse> markAsRead(UUID id);

    Mono<ApiResponse> markAllAsRead(UUID userId);

    Mono<ApiResponse> triggerFollowUpReminders();
}
