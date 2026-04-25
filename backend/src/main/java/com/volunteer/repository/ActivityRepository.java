package com.volunteer.repository;

import com.volunteer.entity.Activity;
import com.volunteer.entity.Activity.ActivityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    
    List<Activity> findByStatus(ActivityStatus status);
    
    List<Activity> findByOrganizerId(Long organizerId);
    
    @Query("SELECT a FROM Activity a WHERE a.status IN ('PUBLISHED', 'ONGOING') ORDER BY a.startTime ASC")
    List<Activity> findAvailableActivities();
    
    @Query("SELECT a FROM Activity a WHERE a.status = 'PUBLISHED' AND a.registeredCount < a.maxParticipants ORDER BY a.startTime ASC")
    List<Activity> findEnrollableActivities();
}
