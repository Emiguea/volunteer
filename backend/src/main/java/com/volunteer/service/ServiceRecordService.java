package com.volunteer.service;

import com.volunteer.entity.Activity;
import com.volunteer.entity.Notification.NotificationType;
import com.volunteer.entity.ServiceRecord;
import com.volunteer.entity.ServiceRecord.CertificateStatus;
import com.volunteer.entity.User;
import com.volunteer.repository.ActivityRepository;
import com.volunteer.repository.ServiceRecordRepository;
import com.volunteer.repository.UserRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ServiceRecordService {
    
    private final ServiceRecordRepository serviceRecordRepository;
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    
    public ServiceRecord createServiceRecord(Long activityId, Long userId, Double hours, String remarks) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (serviceRecordRepository.existsByActivityIdAndUserId(activityId, userId)) {
            throw new RuntimeException("该用户的服务记录已存在");
        }
        
        Integer points = 0;
        if (activity.getPointsPerHour() != null) {
            points = (int) (hours * activity.getPointsPerHour());
        }
        
        ServiceRecord record = new ServiceRecord();
        record.setActivity(activity);
        record.setUser(user);
        record.setHours(hours);
        record.setPoints(points);
        record.setRemarks(remarks);
        record.setCertificateStatus(CertificateStatus.NOT_GENERATED);
        
        record = serviceRecordRepository.save(record);
        
        user.setTotalHours(user.getTotalHours() + hours);
        user.setTotalPoints(user.getTotalPoints() + points);
        userRepository.save(user);
        
        notificationService.createNotification(
                user,
                "志愿服务时长已记录",
                "您参与的活动 '" + activity.getTitle() + "' 已记录服务时长 " + hours + " 小时，获得积分 " + points + " 分。",
                NotificationType.POINTS_AWARDED
        );
        
        return record;
    }
    
    public Optional<ServiceRecord> findById(Long id) {
        return serviceRecordRepository.findById(id);
    }
    
    public List<ServiceRecord> findByUserId(Long userId) {
        return serviceRecordRepository.findByUserId(userId);
    }
    
    public List<ServiceRecord> findByActivityId(Long activityId) {
        return serviceRecordRepository.findByActivityId(activityId);
    }
    
    public Double getTotalHoursByUserId(Long userId) {
        return serviceRecordRepository.sumHoursByUserId(userId);
    }
    
    public Integer getTotalPointsByUserId(Long userId) {
        return serviceRecordRepository.sumPointsByUserId(userId);
    }
    
    public byte[] generateCertificate(Long recordId) {
        ServiceRecord record = serviceRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("服务记录不存在"));
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        try {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            document.add(new Paragraph("志愿服务证明")
                    .setFontSize(24)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(30));
            
            document.add(new Paragraph("编号: VOL-" + record.getId())
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(20));
            
            Table table = new Table(2);
            table.addCell("姓名");
            table.addCell(record.getUser().getName());
            table.addCell("学号");
            table.addCell(record.getUser().getStudentId() != null ? record.getUser().getStudentId() : "-");
            table.addCell("活动名称");
            table.addCell(record.getActivity().getTitle());
            table.addCell("活动时间");
            table.addCell(record.getActivity().getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            table.addCell("服务时长");
            table.addCell(record.getHours() + " 小时");
            table.addCell("获得积分");
            table.addCell(record.getPoints() + " 分");
            
            document.add(table);
            
            document.add(new Paragraph("\n\n本证明由校园志愿服务报名管理平台自动生成。")
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(40));
            
            document.add(new Paragraph("证明生成时间: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER));
            
            document.close();
            
            record.setCertificateStatus(CertificateStatus.GENERATED);
            serviceRecordRepository.save(record);
            
        } catch (Exception e) {
            throw new RuntimeException("生成证明失败: " + e.getMessage());
        }
        
        return outputStream.toByteArray();
    }
    
    public ServiceRecord checkIn(Long recordId) {
        ServiceRecord record = serviceRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("服务记录不存在"));
        
        if (record.getCheckInTime() != null) {
            throw new RuntimeException("已签到");
        }
        
        record.setCheckInTime(LocalDateTime.now());
        return serviceRecordRepository.save(record);
    }
    
    public ServiceRecord checkOut(Long recordId) {
        ServiceRecord record = serviceRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("服务记录不存在"));
        
        if (record.getCheckInTime() == null) {
            throw new RuntimeException("请先签到");
        }
        
        if (record.getCheckOutTime() != null) {
            throw new RuntimeException("已签退");
        }
        
        record.setCheckOutTime(LocalDateTime.now());
        
        long minutes = java.time.Duration.between(record.getCheckInTime(), record.getCheckOutTime()).toMinutes();
        record.setHours((double) minutes / 60);
        
        Activity activity = record.getActivity();
        if (activity.getPointsPerHour() != null) {
            record.setPoints((int) (record.getHours() * activity.getPointsPerHour()));
        }
        
        return serviceRecordRepository.save(record);
    }
}
