package com.service;

import com.dao.NotificationDao;
import com.model.Notification;

import java.util.List;
import java.util.Map;

public class NotificationService {
    private final NotificationDao notificationDao;

    public NotificationService(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    public List<Map<String, Object>> getNotifications(int userId, boolean unreadOnly) {
        return notificationDao.findNotifications(userId, unreadOnly).stream()
                .map(Notification::toMap)
                .toList();
    }

    public void markAllRead(int userId) {
        notificationDao.markAllRead(userId);
    }
}
