package com.volunteer.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ServiceRecordDTO {
    private Long id;
    private Long activityId;
    private String activityTitle;
    private Long userId;
    private String userName;
    private Double hours;
    private Integer points;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String remarks;
    private String certificateStatus;
    private LocalDateTime createdAt;
}
