package com.volunteer.controller;

import com.volunteer.common.Result;
import com.volunteer.entity.Notification;
import com.volunteer.entity.User;
import com.volunteer.service.NotificationService;
import com.volunteer.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    private final UserService userService;
    
    @GetMapping("/user/{userId}")
    public Result<List<NotificationDTO>> getNotificationsByUser(@PathVariable Long userId) {
        List<Notification> notifications = notificationService.findByUserId(userId);
        List<NotificationDTO> dtos = notifications.stream().map(this::toDTO).collect(Collectors.toList());
        return Result.success(dtos);
    }
    
    @GetMapping("/user/{userId}/unread")
    public Result<List<NotificationDTO>> getUnreadNotifications(@PathVariable Long userId) {
        List<Notification> notifications = notificationService.findUnreadByUserId(userId);
        List<NotificationDTO> dtos = notifications.stream().map(this::toDTO).collect(Collectors.toList());
        return Result.success(dtos);
    }
    
    @GetMapping("/user/{userId}/unread/count")
    public Result<Long> getUnreadCount(@PathVariable Long userId) {
        long count = notificationService.countUnreadByUserId(userId);
        return Result.success(count);
    }
    
    @GetMapping("/{id}")
    public Result<NotificationDTO> getNotificationById(@PathVariable Long id) {
        return notificationService.findById(id)
                .map(notif -> Result.success(toDTO(notif)))
                .orElse(Result.error("通知不存在"));
    }
    
    @PostMapping
    public Result<NotificationDTO> createNotification(
            @RequestParam Long userId,
            @RequestParam String title,
            @RequestParam String content) {
        
        try {
            User user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Notification notification = notificationService.createNotification(
                    user, title, content, null);
            
            return Result.success(toDTO(notification));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/read")
    public Result<NotificationDTO> markAsRead(@PathVariable Long id) {
        try {
            Notification notification = notificationService.markAsRead(id);
            return Result.success(toDTO(notification));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/user/{userId}/read-all")
    public Result<Void> markAllAsRead(@PathVariable Long userId) {
        notificationService.markAllAsRead(userId);
        return Result.success();
    }
    
    private NotificationDTO toDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setUserId(notification.getUser() != null ? notification.getUser().getId() : null);
        dto.setTitle(notification.getTitle());
        dto.setContent(notification.getContent());
        dto.setType(notification.getType() != null ? notification.getType().name() : null);
        dto.setIsRead(notification.getIsRead());
        dto.setSentAt(notification.getSentAt());
        dto.setReadAt(notification.getReadAt());
        return dto;
    }
    
    @Data
    public static class NotificationDTO {
        private Long id;
        private Long userId;
        private String title;
        private String content;
        private String type;
        private Boolean isRead;
        private LocalDateTime sentAt;
        private LocalDateTime readAt;
    }
}
