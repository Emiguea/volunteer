package com.volunteer.repository;

import com.volunteer.entity.Registration;
import com.volunteer.entity.Registration.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    
    List<Registration> findByActivityId(Long activityId);
    
    List<Registration> findByUserId(Long userId);
    
    List<Registration> findByActivityIdAndStatus(Long activityId, RegistrationStatus status);
    
    List<Registration> findByUserIdAndStatus(Long userId, RegistrationStatus status);
    
    Optional<Registration> findByActivityIdAndUserId(Long activityId, Long userId);
    
    boolean existsByActivityIdAndUserId(Long activityId, Long userId);
    
    long countByActivityIdAndStatus(Long activityId, RegistrationStatus status);
}
