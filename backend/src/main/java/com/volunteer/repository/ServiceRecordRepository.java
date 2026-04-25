package com.volunteer.repository;

import com.volunteer.entity.ServiceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRecordRepository extends JpaRepository<ServiceRecord, Long> {
    
    List<ServiceRecord> findByUserId(Long userId);
    
    List<ServiceRecord> findByActivityId(Long activityId);
    
    Optional<ServiceRecord> findByActivityIdAndUserId(Long activityId, Long userId);
    
    @Query("SELECT COALESCE(SUM(s.hours), 0) FROM ServiceRecord s WHERE s.user.id = :userId")
    Double sumHoursByUserId(Long userId);
    
    @Query("SELECT COALESCE(SUM(s.points), 0) FROM ServiceRecord s WHERE s.user.id = :userId")
    Integer sumPointsByUserId(Long userId);
    
    boolean existsByActivityIdAndUserId(Long activityId, Long userId);
}
