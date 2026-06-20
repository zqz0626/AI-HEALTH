package com.aihealth.service.impl;

import com.aihealth.entity.Notification;
import com.aihealth.repository.NotificationRepository;
import com.aihealth.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public Notification createNotification(String username, String title, String content, String type, Long reportId) {
        Notification notification = new Notification();
        notification.setUsername(username);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setReportId(reportId);
        notification.setIsRead(false);
        notification.setLocked(true); // 未读通知自动上锁

        Notification saved = notificationRepository.save(notification);
        logger.info("通知已创建 - 用户: {}, 类型: {}, 标题: {}", username, type, title);
        return saved;
    }

    @Override
    public List<Notification> getNotifications(String username) {
        return notificationRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    @Override
    public int getUnreadCount(String username) {
        return notificationRepository.countByUsernameAndIsReadFalse(username);
    }

    @Override
    public boolean markAsRead(Long id) {
        int updated = notificationRepository.markAsRead(id);
        if (updated > 0) {
            logger.debug("通知 {} 已标记为已读", id);
            return true;
        }
        return false;
    }

    @Override
    public int markAllAsRead(String username) {
        int count = notificationRepository.markAllAsRead(username);
        logger.info("用户 {} 的全部未读通知已标记为已读，共 {} 条", username, count);
        return count;
    }

    @Override
    public int deleteNotification(Long id, String username) {
        Notification notification = notificationRepository.findById(id).orElse(null);
        if (notification == null || !notification.getUsername().equals(username)) {
            return 1; // 不存在或无权
        }
        if (notification.isLocked()) {
            logger.warn("尝试删除上锁通知 {} - 用户: {}", id, username);
            return 2; // 已上锁
        }
        notificationRepository.deleteById(id);
        logger.info("通知 {} 已删除 - 用户: {}", id, username);
        return 0; // 成功
    }

    @Override
    public int deleteAllNotifications(String username) {
        long lockedCount = notificationRepository.countLockedByUsername(username);
        int deletedCount = notificationRepository.deleteAllUnlockedByUsername(username);
        logger.info("用户 {} 的一键删除完成：删除 {} 条，跳过上锁 {} 条", username, deletedCount, lockedCount);
        return deletedCount;
    }

    @Override
    public boolean toggleLock(Long id, String username, boolean locked) {
        Notification notification = notificationRepository.findById(id).orElse(null);
        if (notification == null || !notification.getUsername().equals(username)) {
            return false;
        }
        // 未读通知必须保持上锁状态
        if (!notification.getIsRead() && !locked) {
            logger.warn("尝试解锁未读通知 {} - 用户: {}", id, username);
            return false;
        }
        notification.setLocked(locked);
        notificationRepository.save(notification);
        logger.info("通知 {} 锁定状态已变更为 {} - 用户: {}", id, locked, username);
        return true;
    }

    @Override
    public int deleteAllUnlocked(String username) {
        int count = notificationRepository.deleteAllUnlockedByUsername(username);
        logger.info("用户 {} 的未上锁通知已删除，共 {} 条", username, count);
        return count;
    }

    @Override
    public long countLocked(String username) {
        return notificationRepository.countLockedByUsername(username);
    }
}
