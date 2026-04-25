package com.volunteer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notifications")
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 2000)
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;
    
    private Boolean isRead = false;
    
    private LocalDateTime sentAt;
    
    private LocalDateTime readAt;
    
    @PrePersist
    protected void onCreate() {
        sentAt = LocalDateTime.now();
    }
    
    public enum NotificationType {
        REGISTRATION_APPROVED,
        REGISTRATION_REJECTED,
        ACTIVITY_STARTED,
        ACTIVITY_COMPLETED,
        CERTIFICATE_READY,
        POINTS_AWARDED,
        SYSTEM_MESSAGE
    }
}
