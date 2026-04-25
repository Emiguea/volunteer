package com.volunteer.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {
    private Long id;
    private String title;
    private String description;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxParticipants;
    private Integer registeredCount;
    private Integer approvedCount;
    private Double serviceHours;
    private Integer pointsPerHour;
    private String status;
    private Long organizerId;
    private String organizerName;
    private LocalDateTime createdAt;
}
