package com.volunteer.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String name;
    private String studentId;
    private String phone;
    private String email;
    private String role;
    private Integer totalPoints;
    private Double totalHours;
    private LocalDateTime createdAt;
}
