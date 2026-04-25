package com.volunteer.controller;

import com.volunteer.common.Result;
import com.volunteer.dto.RegistrationDTO;
import com.volunteer.entity.Registration;
import com.volunteer.entity.Registration.RegistrationStatus;
import com.volunteer.entity.User;
import com.volunteer.service.RegistrationService;
import com.volunteer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {
    
    private final RegistrationService registrationService;
    private final UserService userService;
    
    @GetMapping
    public Result<List<RegistrationDTO>> getAllRegistrations(
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status) {
        
        List<Registration> registrations;
        
        if (activityId != null && status != null) {
            registrations = registrationService.findByActivityIdAndStatus(
                    activityId, RegistrationStatus.valueOf(status));
        } else if (activityId != null) {
            registrations = registrationService.findByActivityId(activityId);
        } else if (userId != null) {
            registrations = registrationService.findByUserId(userId);
        } else {
            return Result.error("请提供 activityId 或 userId");
        }
        
        List<RegistrationDTO> dtos = registrations.stream().map(this::toDTO).collect(Collectors.toList());
        return Result.success(dtos);
    }
    
    @GetMapping("/{id}")
    public Result<RegistrationDTO> getRegistrationById(@PathVariable Long id) {
        return registrationService.findById(id)
                .map(reg -> Result.success(toDTO(reg)))
                .orElse(Result.error("报名记录不存在"));
    }
    
    @PostMapping
    public Result<RegistrationDTO> createRegistration(
            @RequestParam Long activityId,
            @RequestParam Long userId,
            @RequestParam(required = false) String motivation,
            @RequestParam(required = false) String skills) {
        
        try {
            User user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Registration registration = registrationService.createRegistration(
                    activityId, user, motivation, skills);
            
            return Result.success(toDTO(registration));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/approve")
    public Result<RegistrationDTO> approveRegistration(
            @PathVariable Long id,
            @RequestParam(required = false) String comments) {
        try {
            Registration registration = registrationService.approveRegistration(id, comments);
            return Result.success(toDTO(registration));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/reject")
    public Result<RegistrationDTO> rejectRegistration(
            @PathVariable Long id,
            @RequestParam(required = false) String comments) {
        try {
            Registration registration = registrationService.rejectRegistration(id, comments);
            return Result.success(toDTO(registration));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/cancel")
    public Result<RegistrationDTO> cancelRegistration(
            @PathVariable Long id,
            @RequestParam Long userId) {
        try {
            User user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Registration registration = registrationService.cancelRegistration(id, user);
            return Result.success(toDTO(registration));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    private RegistrationDTO toDTO(Registration registration) {
        RegistrationDTO dto = new RegistrationDTO();
        dto.setId(registration.getId());
        dto.setActivityId(registration.getActivity() != null ? registration.getActivity().getId() : null);
        dto.setActivityTitle(registration.getActivity() != null ? registration.getActivity().getTitle() : null);
        dto.setUserId(registration.getUser() != null ? registration.getUser().getId() : null);
        dto.setUserName(registration.getUser() != null ? registration.getUser().getName() : null);
        dto.setStudentId(registration.getUser() != null ? registration.getUser().getStudentId() : null);
        dto.setStatus(registration.getStatus() != null ? registration.getStatus().name() : null);
        dto.setMotivation(registration.getMotivation());
        dto.setSkills(registration.getSkills());
        dto.setAdminComments(registration.getAdminComments());
        dto.setAppliedAt(registration.getAppliedAt());
        dto.setReviewedAt(registration.getReviewedAt());
        return dto;
    }
}
