package com.taskmanager.service;

import com.taskmanager.dto.response.NotificationResponse;
import com.taskmanager.entity.User;
import java.util.List;

public interface NotificationService {
    void createNotification(User user, String message, String type, Long relatedEntityId);
    List<NotificationResponse> getUserNotifications(User user);
    void markAsRead(Long notificationId, User user);
    void markAllAsRead(User user);
    int getUnreadCount(User user);
}
