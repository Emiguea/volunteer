package com.volunteer.service;

import com.volunteer.entity.Activity;
import com.volunteer.entity.Activity.ActivityStatus;
import com.volunteer.entity.Registration;
import com.volunteer.entity.Registration.RegistrationStatus;
import com.volunteer.entity.User;
import com.volunteer.repository.ActivityRepository;
import com.volunteer.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ActivityService {
    
    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;
    private final NotificationService notificationService;
    
    public Activity createActivity(Activity activity, User organizer) {
        activity.setOrganizer(organizer);
        activity.setStatus(ActivityStatus.DRAFT);
        activity.setRegisteredCount(0);
        activity.setApprovedCount(0);
        return activityRepository.save(activity);
    }
    
    public Activity publishActivity(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        if (activity.getStatus() != ActivityStatus.DRAFT) {
            throw new RuntimeException("只能发布草稿状态的活动");
        }
        
        activity.setStatus(ActivityStatus.PUBLISHED);
        return activityRepository.save(activity);
    }
    
    public Optional<Activity> findById(Long id) {
        return activityRepository.findById(id);
    }
    
    public List<Activity> findAll() {
        return activityRepository.findAll();
    }
    
    public List<Activity> findAvailableActivities() {
        return activityRepository.findAvailableActivities();
    }
    
    public List<Activity> findByOrganizer(User organizer) {
        return activityRepository.findByOrganizerId(organizer.getId());
    }
    
    public Activity updateActivity(Long id, Activity activityDetails) {
        return activityRepository.findById(id)
                .map(activity -> {
                    if (activityDetails.getTitle() != null) activity.setTitle(activityDetails.getTitle());
                    if (activityDetails.getDescription() != null) activity.setDescription(activityDetails.getDescription());
                    if (activityDetails.getLocation() != null) activity.setLocation(activityDetails.getLocation());
                    if (activityDetails.getStartTime() != null) activity.setStartTime(activityDetails.getStartTime());
                    if (activityDetails.getEndTime() != null) activity.setEndTime(activityDetails.getEndTime());
                    if (activityDetails.getMaxParticipants() != null) activity.setMaxParticipants(activityDetails.getMaxParticipants());
                    if (activityDetails.getServiceHours() != null) activity.setServiceHours(activityDetails.getServiceHours());
                    if (activityDetails.getPointsPerHour() != null) activity.setPointsPerHour(activityDetails.getPointsPerHour());
                    return activityRepository.save(activity);
                })
                .orElseThrow(() -> new RuntimeException("活动不存在"));
    }
    
    public void deleteActivity(Long id) {
        activityRepository.deleteById(id);
    }
    
    public Activity cancelActivity(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        activity.setStatus(ActivityStatus.CANCELLED);
        
        List<Registration> registrations = registrationRepository.findByActivityIdAndStatus(
                id, RegistrationStatus.APPROVED);
        
        for (Registration registration : registrations) {
            registration.setStatus(RegistrationStatus.CANCELLED);
            registrationRepository.save(registration);
            
            notificationService.createNotification(
                    registration.getUser(),
                    "活动取消通知",
                    "您报名参加的活动 '" + activity.getTitle() + "' 已取消。",
                    null
            );
        }
        
        return activityRepository.save(activity);
    }
    
    public Activity completeActivity(Long id) {
        Activity activity = activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        activity.setStatus(ActivityStatus.COMPLETED);
        return activityRepository.save(activity);
    }
    
    public void incrementRegisteredCount(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setRegisteredCount(activity.getRegisteredCount() + 1);
        activityRepository.save(activity);
    }
    
    public void incrementApprovedCount(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        activity.setApprovedCount(activity.getApprovedCount() + 1);
        activityRepository.save(activity);
    }
}
