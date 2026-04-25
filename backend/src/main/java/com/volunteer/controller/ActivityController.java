package com.volunteer.controller;

import com.volunteer.common.Result;
import com.volunteer.dto.ActivityDTO;
import com.volunteer.entity.Activity;
import com.volunteer.entity.Activity.ActivityStatus;
import com.volunteer.entity.User;
import com.volunteer.service.ActivityService;
import com.volunteer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {
    
    private final ActivityService activityService;
    private final UserService userService;
    
    @GetMapping
    public Result<List<ActivityDTO>> getAllActivities() {
        List<Activity> activities = activityService.findAll();
        List<ActivityDTO> dtos = activities.stream().map(this::toDTO).collect(Collectors.toList());
        return Result.success(dtos);
    }
    
    @GetMapping("/available")
    public Result<List<ActivityDTO>> getAvailableActivities() {
        List<Activity> activities = activityService.findAvailableActivities();
        List<ActivityDTO> dtos = activities.stream().map(this::toDTO).collect(Collectors.toList());
        return Result.success(dtos);
    }
    
    @GetMapping("/{id}")
    public Result<ActivityDTO> getActivityById(@PathVariable Long id) {
        return activityService.findById(id)
                .map(activity -> Result.success(toDTO(activity)))
                .orElse(Result.error("活动不存在"));
    }
    
    @GetMapping("/organizer/{organizerId}")
    public Result<List<ActivityDTO>> getActivitiesByOrganizer(@PathVariable Long organizerId) {
        return userService.findById(organizerId)
                .map(user -> {
                    List<Activity> activities = activityService.findByOrganizer(user);
                    List<ActivityDTO> dtos = activities.stream().map(this::toDTO).collect(Collectors.toList());
                    return Result.success(dtos);
                })
                .orElse(Result.error("组织者不存在"));
    }
    
    @PostMapping
    public Result<ActivityDTO> createActivity(@RequestBody Activity activity, @RequestParam Long organizerId) {
        try {
            User organizer = userService.findById(organizerId)
                    .orElseThrow(() -> new RuntimeException("组织者不存在"));
            Activity created = activityService.createActivity(activity, organizer);
            return Result.success(toDTO(created));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public Result<ActivityDTO> updateActivity(@PathVariable Long id, @RequestBody Activity activityDetails) {
        try {
            Activity updated = activityService.updateActivity(id, activityDetails);
            return Result.success(toDTO(updated));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/publish")
    public Result<ActivityDTO> publishActivity(@PathVariable Long id) {
        try {
            Activity published = activityService.publishActivity(id);
            return Result.success(toDTO(published));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/cancel")
    public Result<ActivityDTO> cancelActivity(@PathVariable Long id) {
        try {
            Activity cancelled = activityService.cancelActivity(id);
            return Result.success(toDTO(cancelled));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/complete")
    public Result<ActivityDTO> completeActivity(@PathVariable Long id) {
        try {
            Activity completed = activityService.completeActivity(id);
            return Result.success(toDTO(completed));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success();
    }
    
    private ActivityDTO toDTO(Activity activity) {
        ActivityDTO dto = new ActivityDTO();
        dto.setId(activity.getId());
        dto.setTitle(activity.getTitle());
        dto.setDescription(activity.getDescription());
        dto.setLocation(activity.getLocation());
        dto.setStartTime(activity.getStartTime());
        dto.setEndTime(activity.getEndTime());
        dto.setMaxParticipants(activity.getMaxParticipants());
        dto.setRegisteredCount(activity.getRegisteredCount());
        dto.setApprovedCount(activity.getApprovedCount());
        dto.setServiceHours(activity.getServiceHours());
        dto.setPointsPerHour(activity.getPointsPerHour());
        dto.setStatus(activity.getStatus() != null ? activity.getStatus().name() : null);
        if (activity.getOrganizer() != null) {
            dto.setOrganizerId(activity.getOrganizer().getId());
            dto.setOrganizerName(activity.getOrganizer().getName());
        }
        dto.setCreatedAt(activity.getCreatedAt());
        return dto;
    }
}
