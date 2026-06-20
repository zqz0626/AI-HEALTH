package com.aihealth.service;

import com.aihealth.entity.Notification;
import java.util.List;

public interface NotificationService {

    Notification createNotification(String username, String title, String content, String type, Long reportId);

    List<Notification> getNotifications(String username);

    int getUnreadCount(String username);

    boolean markAsRead(Long id);

    int markAllAsRead(String username);

    int deleteNotification(Long id, String username);

    int deleteAllNotifications(String username);


    boolean toggleLock(Long id, String username, boolean locked);

    int deleteAllUnlocked(String username);

    long countLocked(String username);
}
