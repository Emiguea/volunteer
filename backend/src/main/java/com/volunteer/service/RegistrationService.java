package com.volunteer.service;

import com.volunteer.entity.Activity;
import com.volunteer.entity.Activity.ActivityStatus;
import com.volunteer.entity.Notification.NotificationType;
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
public class RegistrationService {
    
    private final RegistrationRepository registrationRepository;
    private final ActivityRepository activityRepository;
    private final NotificationService notificationService;
    
    public Registration createRegistration(Long activityId, User user, String motivation, String skills) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        if (activity.getStatus() != ActivityStatus.PUBLISHED) {
            throw new RuntimeException("该活动不可报名");
        }
        
        if (activity.getRegisteredCount() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动报名人数已满");
        }
        
        if (registrationRepository.existsByActivityIdAndUserId(activityId, user.getId())) {
            throw new RuntimeException("您已报名该活动");
        }
        
        Registration registration = new Registration();
        registration.setActivity(activity);
        registration.setUser(user);
        registration.setMotivation(motivation);
        registration.setSkills(skills);
        registration.setStatus(RegistrationStatus.PENDING);
        
        registration = registrationRepository.save(registration);
        
        Activity updatedActivity = activityRepository.findById(activityId).get();
        updatedActivity.setRegisteredCount(updatedActivity.getRegisteredCount() + 1);
        activityRepository.save(updatedActivity);
        
        return registration;
    }
    
    public Optional<Registration> findById(Long id) {
        return registrationRepository.findById(id);
    }
    
    public List<Registration> findByActivityId(Long activityId) {
        return registrationRepository.findByActivityId(activityId);
    }
    
    public List<Registration> findByUserId(Long userId) {
        return registrationRepository.findByUserId(userId);
    }
    
    public List<Registration> findByActivityIdAndStatus(Long activityId, RegistrationStatus status) {
        return registrationRepository.findByActivityIdAndStatus(activityId, status);
    }
    
    public Registration approveRegistration(Long id, String comments) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        
        if (registration.getStatus() != RegistrationStatus.PENDING) {
            throw new RuntimeException("只能审核待处理的报名");
        }
        
        Activity activity = registration.getActivity();
        if (activity.getApprovedCount() >= activity.getMaxParticipants()) {
            throw new RuntimeException("该活动录取人数已满");
        }
        
        registration.setStatus(RegistrationStatus.APPROVED);
        registration.setAdminComments(comments);
        registration.setReviewedAt(LocalDateTime.now());
        
        registration = registrationRepository.save(registration);
        
        activity.setApprovedCount(activity.getApprovedCount() + 1);
        activityRepository.save(activity);
        
        notificationService.createNotification(
                registration.getUser(),
                "报名审核通过",
                "恭喜您报名参加的活动 '" + activity.getTitle() + "' 已通过审核！",
                NotificationType.REGISTRATION_APPROVED
        );
        
        return registration;
    }
    
    public Registration rejectRegistration(Long id, String comments) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        
        if (registration.getStatus() != RegistrationStatus.PENDING) {
            throw new RuntimeException("只能审核待处理的报名");
        }
        
        registration.setStatus(RegistrationStatus.REJECTED);
        registration.setAdminComments(comments);
        registration.setReviewedAt(LocalDateTime.now());
        
        registration = registrationRepository.save(registration);
        
        notificationService.createNotification(
                registration.getUser(),
                "报名审核未通过",
                "很遗憾，您报名参加的活动 '" + registration.getActivity().getTitle() + "' 未通过审核。原因: " + comments,
                NotificationType.REGISTRATION_REJECTED
        );
        
        return registration;
    }
    
    public Registration cancelRegistration(Long id, User user) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        
        if (!registration.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权取消他人的报名");
        }
        
        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new RuntimeException("报名已取消");
        }
        
        if (registration.getActivity().getStatus() == ActivityStatus.ONGOING) {
            throw new RuntimeException("活动进行中，无法取消报名");
        }
        
        if (registration.getStatus() == RegistrationStatus.APPROVED) {
            Activity activity = registration.getActivity();
            activity.setApprovedCount(activity.getApprovedCount() - 1);
            activityRepository.save(activity);
        }
        
        Activity activity = registration.getActivity();
        activity.setRegisteredCount(activity.getRegisteredCount() - 1);
        activityRepository.save(activity);
        
        registration.setStatus(RegistrationStatus.CANCELLED);
        return registrationRepository.save(registration);
    }
}
