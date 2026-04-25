package com.volunteer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "service_records")
public class ServiceRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private Double hours;
    
    private Integer points;
    
    private LocalDateTime checkInTime;
    
    private LocalDateTime checkOutTime;
    
    @Column(length = 1000)
    private String remarks;
    
    @Enumerated(EnumType.STRING)
    private CertificateStatus certificateStatus;
    
    private String certificateUrl;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (certificateStatus == null) {
            certificateStatus = CertificateStatus.NOT_GENERATED;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum CertificateStatus {
        NOT_GENERATED,
        GENERATED,
        SENT
    }
}
