package com.volunteer.controller;

import com.volunteer.common.Result;
import com.volunteer.dto.ServiceRecordDTO;
import com.volunteer.entity.ServiceRecord;
import com.volunteer.service.ServiceRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/service-records")
@RequiredArgsConstructor
public class ServiceRecordController {
    
    private final ServiceRecordService serviceRecordService;
    
    @GetMapping
    public Result<List<ServiceRecordDTO>> getServiceRecords(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long activityId) {
        
        List<ServiceRecord> records;
        
        if (userId != null) {
            records = serviceRecordService.findByUserId(userId);
        } else if (activityId != null) {
            records = serviceRecordService.findByActivityId(activityId);
        } else {
            return Result.error("请提供 userId 或 activityId");
        }
        
        List<ServiceRecordDTO> dtos = records.stream().map(this::toDTO).collect(Collectors.toList());
        return Result.success(dtos);
    }
    
    @GetMapping("/{id}")
    public Result<ServiceRecordDTO> getServiceRecordById(@PathVariable Long id) {
        return serviceRecordService.findById(id)
                .map(record -> Result.success(toDTO(record)))
                .orElse(Result.error("服务记录不存在"));
    }
    
    @GetMapping("/stats")
    public Result<StatsDTO> getStats(@RequestParam Long userId) {
        Double totalHours = serviceRecordService.getTotalHoursByUserId(userId);
        Integer totalPoints = serviceRecordService.getTotalPointsByUserId(userId);
        
        StatsDTO stats = new StatsDTO();
        stats.setTotalHours(totalHours);
        stats.setTotalPoints(totalPoints);
        
        return Result.success(stats);
    }
    
    @PostMapping
    public Result<ServiceRecordDTO> createServiceRecord(
            @RequestParam Long activityId,
            @RequestParam Long userId,
            @RequestParam Double hours,
            @RequestParam(required = false) String remarks) {
        
        try {
            ServiceRecord record = serviceRecordService.createServiceRecord(
                    activityId, userId, hours, remarks);
            return Result.success(toDTO(record));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/{id}/certificate")
    public ResponseEntity<byte[]> generateCertificate(@PathVariable Long id) {
        try {
            byte[] pdfBytes = serviceRecordService.generateCertificate(id);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "service-certificate-" + id + ".pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/checkin")
    public Result<ServiceRecordDTO> checkIn(@PathVariable Long id) {
        try {
            ServiceRecord record = serviceRecordService.checkIn(id);
            return Result.success(toDTO(record));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/checkout")
    public Result<ServiceRecordDTO> checkOut(@PathVariable Long id) {
        try {
            ServiceRecord record = serviceRecordService.checkOut(id);
            return Result.success(toDTO(record));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    private ServiceRecordDTO toDTO(ServiceRecord record) {
        ServiceRecordDTO dto = new ServiceRecordDTO();
        dto.setId(record.getId());
        dto.setActivityId(record.getActivity() != null ? record.getActivity().getId() : null);
        dto.setActivityTitle(record.getActivity() != null ? record.getActivity().getTitle() : null);
        dto.setUserId(record.getUser() != null ? record.getUser().getId() : null);
        dto.setUserName(record.getUser() != null ? record.getUser().getName() : null);
        dto.setHours(record.getHours());
        dto.setPoints(record.getPoints());
        dto.setCheckInTime(record.getCheckInTime());
        dto.setCheckOutTime(record.getCheckOutTime());
        dto.setRemarks(record.getRemarks());
        dto.setCertificateStatus(record.getCertificateStatus() != null ? record.getCertificateStatus().name() : null);
        dto.setCreatedAt(record.getCreatedAt());
        return dto;
    }
    
    @lombok.Data
    public static class StatsDTO {
        private Double totalHours;
        private Integer totalPoints;
    }
}
