package com.aihealth.controller;

import com.aihealth.entity.Notification;
import com.aihealth.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@CrossOrigin(origins = "*", maxAge = 3600)
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationService notificationService;

    @Autowired
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<?> getNotifications(@RequestParam("username") String username) {
        logger.debug("获取用户 {} 的通知列表", username);
        List<Notification> notifications = notificationService.getNotifications(username);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadCount(@RequestParam("username") String username) {
        int count = notificationService.getUnreadCount(username);
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable("id") Long id) {
        boolean success = notificationService.markAsRead(id);
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("success", true);
            result.put("message", "标记已读成功");
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "通知不存在或已读");
            return ResponseEntity.ok(result);
        }
    }

    @PutMapping("/read-all")
    public ResponseEntity<?> markAllAsRead(@RequestParam("username") String username) {
        int count = notificationService.markAllAsRead(username);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "已标记" + count + "条通知为已读");
        result.put("count", count);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotification(@PathVariable("id") Long id,
                                                @RequestParam("username") String username) {
        int status = notificationService.deleteNotification(id, username);
        Map<String, Object> result = new HashMap<>();
        if (status == 0) {
            result.put("success", true);
            result.put("message", "通知已删除");
        } else if (status == 2) {
            result.put("success", false);
            result.put("code", "LOCKED");
            result.put("message", "通知已上锁，请先解锁后再删除");
        } else {
            result.put("success", false);
            result.put("message", "通知不存在或无权删除");
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/all")
    public ResponseEntity<?> deleteAllNotifications(@RequestParam("username") String username) {
        long lockedCount = notificationService.countLocked(username);
        int deletedCount = notificationService.deleteAllNotifications(username);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "已删除" + deletedCount + "条通知" + (lockedCount > 0 ? "，已跳过" + lockedCount + "条上锁通知" : ""));
        result.put("count", deletedCount);
        result.put("skipped", lockedCount);
        return ResponseEntity.ok(result);
    }


    @PutMapping("/{id}/lock")
    public ResponseEntity<?> toggleLock(@PathVariable("id") Long id,
                                        @RequestParam("username") String username,
                                        @RequestParam("locked") boolean locked) {
        boolean success = notificationService.toggleLock(id, username, locked);
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("success", true);
            result.put("message", locked ? "通知已上锁" : "通知已解锁");
            result.put("locked", locked);
        } else {
            result.put("success", false);
            result.put("message", "通知不存在或无权操作");
        }
        return ResponseEntity.ok(result);
    }

    /**
     * 创建通知
     */
    @PostMapping
    public ResponseEntity<?> createNotification(@RequestBody Map<String, Object> request) {
        String username = request.get("username") != null ? (String) request.get("username") : null;
        String title = request.get("title") != null ? (String) request.get("title") : "系统通知";
        String content = request.get("content") != null ? (String) request.get("content") : "";
        String type = request.get("type") != null ? (String) request.get("type") : "system";
        Long reportId = null;
        if (request.get("reportId") != null) {
            try {
                reportId = Long.valueOf(request.get("reportId").toString());
            } catch (NumberFormatException e) {
                logger.warn("reportId 格式错误: {}", request.get("reportId"));
            }
        }

        if (username == null || username.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "用户名不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        Notification notification = notificationService.createNotification(username, title, content, type, reportId);
        return ResponseEntity.ok(notification);
    }
}
