package com.volunteer.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RegistrationDTO {
    private Long id;
    private Long activityId;
    private String activityTitle;
    private Long userId;
    private String userName;
    private String studentId;
    private String status;
    private String motivation;
    private String skills;
    private String adminComments;
    private LocalDateTime appliedAt;
    private LocalDateTime reviewedAt;
}
