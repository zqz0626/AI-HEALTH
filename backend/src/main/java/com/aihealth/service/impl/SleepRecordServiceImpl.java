package com.aihealth.service.impl;

import com.aihealth.entity.SleepRecord;
import com.aihealth.entity.SleepPhoto;
import com.aihealth.repository.SleepRecordRepository;
import com.aihealth.service.ScreenshotAnalysisService;
import com.aihealth.service.SleepRecordService;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class SleepRecordServiceImpl implements SleepRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(SleepRecordServiceImpl.class);

    @Autowired
    private SleepRecordRepository sleepRecordRepository;

    @Autowired
    private ScreenshotAnalysisService screenshotAnalysisService;
    
    @Override
    public List<SleepRecord> getSleepRecordsByUsername(String username) {
        List<SleepRecord> records = sleepRecordRepository.findByUsername(username);
        for (SleepRecord record : records) {
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }
    
    @Override
    public List<SleepRecord> getSleepRecordsByUsernameAndMonth(String username, int year, int month) {
        try {
            java.time.LocalDateTime startDate = java.time.LocalDateTime.of(year, month, 1, 0, 0);
            java.time.LocalDateTime endDate = startDate.plusMonths(1);
            List<SleepRecord> records = sleepRecordRepository.findByUsernameAndSleepTimeMonth(username, startDate, endDate);
            for (SleepRecord record : records) {
                Hibernate.initialize(record.getPhotos());
            }
            return records;
        } catch (Exception e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }
    
    @Override
    public List<SleepRecord> getSleepRecordsByUsernameAndDateRange(String username, String startDate, String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime start = LocalDateTime.parse(startDate, formatter);
        LocalDateTime end = LocalDateTime.parse(endDate, formatter);
        List<SleepRecord> records = sleepRecordRepository.findByUsernameAndSleepTimeBetween(username, start, end);
        for (SleepRecord record : records) {
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }
    
    @Override
    @Transactional
    public SleepRecord addSleepRecord(SleepRecord sleepRecord) {
        return addSleepRecord(sleepRecord, true);
    }

    @Override
    @Transactional
    public SleepRecord addSleepRecord(SleepRecord sleepRecord, boolean enableAi) {
        if (sleepRecord == null) {
            throw new IllegalArgumentException("Sleep record cannot be null");
        }
        SleepRecord saved = sleepRecordRepository.save(sleepRecord);
        
        // 根据 enableAi 参数决定是否调用AI分析
        if (enableAi && saved.getPhotos() != null && !saved.getPhotos().isEmpty()) {
            triggerScreenshotAnalysis(saved);
        }
        
        return saved;
    }
    
    @Override
    @Transactional
    public SleepRecord updateSleepRecord(SleepRecord sleepRecord) {
        return updateSleepRecord(sleepRecord, true);
    }

    @Override
    @Transactional
    public SleepRecord updateSleepRecord(SleepRecord sleepRecord, boolean enableAi) {
        if (sleepRecord == null) {
            throw new IllegalArgumentException("Sleep record cannot be null");
        }
        SleepRecord saved = sleepRecordRepository.save(sleepRecord);
        
        // 根据 enableAi 参数决定是否调用AI分析
        if (enableAi && saved.getPhotos() != null && !saved.getPhotos().isEmpty()) {
            triggerScreenshotAnalysis(saved);
        }
        
        return saved;
    }
    
    @Override
    @Transactional
    public void deleteSleepRecord(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        sleepRecordRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void batchDeleteSleepRecords(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        sleepRecordRepository.deleteAllById(ids);
    }
    
    @Override
    public SleepRecord getSleepRecordById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        return sleepRecordRepository.findById(id).orElse(null);
    }

    /**
     * 触发截图识别，将识别结果追加到备注
     */
    @Transactional
    public void triggerScreenshotAnalysis(SleepRecord sleepRecord) {
        if (sleepRecord == null || sleepRecord.getPhotos() == null || sleepRecord.getPhotos().isEmpty()) {
            return;
        }
        try {
            // 收集所有图片的Base64和类型
            List<String> imagesBase64 = new ArrayList<>();
            List<String> contentTypes = new ArrayList<>();

            for (SleepPhoto photo : sleepRecord.getPhotos()) {
                if (photo.getPhotoData() != null && photo.getPhotoData().length > 0) {
                    imagesBase64.add(java.util.Base64.getEncoder().encodeToString(photo.getPhotoData()));
                    contentTypes.add(photo.getContentType() != null ? photo.getContentType() : "image/jpeg");
                }
            }

            if (imagesBase64.isEmpty()) {
                return;
            }

            // 批量处理所有图片
            Map<String, Object> result;
            if (imagesBase64.size() == 1) {
                result = screenshotAnalysisService.analyzeScreenshot(imagesBase64.get(0), contentTypes.get(0), "sleep");
            } else {
                result = screenshotAnalysisService.analyzeScreenshots(imagesBase64, contentTypes, "sleep");
            }

            Map<String, Object> data = (Map<String, Object>) result.get("structuredData");
            String extraNotes = (String) result.get("extraNotes");

            StringBuilder notesUpdate = new StringBuilder();
            if (data != null && !data.isEmpty()) {
                // 提取睡眠数据
                Object duration = data.get("duration");
                Object sleepScore = data.get("sleepScore");
                Object sleepQuality = data.get("sleepQuality");
                Object deepSleepMinutes = data.get("deepSleepMinutes");
                Object remMinutes = data.get("remMinutes");
                Object lightSleepMinutes = data.get("lightSleepMinutes");
                Object awakeCount = data.get("awakeCount");

                if (duration != null) {
                    notesUpdate.append("[截图提取] 时长:").append(duration).append("分钟; ");
                }
                if (sleepScore != null) {
                    notesUpdate.append("评分:").append(sleepScore).append("; ");
                }
                if (sleepQuality != null) {
                    notesUpdate.append("质量:").append(sleepQuality).append("; ");
                }
                if (deepSleepMinutes != null) {
                    notesUpdate.append("深睡:").append(deepSleepMinutes).append("分钟; ");
                }
                if (remMinutes != null) {
                    notesUpdate.append("REM:").append(remMinutes).append("分钟; ");
                }
                if (lightSleepMinutes != null) {
                    notesUpdate.append("浅睡:").append(lightSleepMinutes).append("分钟; ");
                }
                if (awakeCount != null) {
                    notesUpdate.append("醒来:").append(awakeCount).append("次; ");
                }

                // 存储原始提取JSON
                sleepRecord.setScreenshotData(toJsonString(data));
            }

            // 将未匹配到列的信息放入备注
            if (extraNotes != null && !extraNotes.isEmpty()) {
                notesUpdate.append("[其他] ").append(extraNotes);
            }

            // 追加备注到原有内容（使用 | 分隔）
            String existingNotes = sleepRecord.getNotes() != null ? sleepRecord.getNotes() : "";
            if (notesUpdate.length() > 0) {
                String prefix = existingNotes.isEmpty() ? "" : " | ";
                sleepRecord.setNotes(existingNotes + prefix + notesUpdate.toString());
            }

            sleepRecordRepository.save(sleepRecord);
            logger.info("睡眠截图识别完成 - sleepRecordId: {}, 图片数量: {}", sleepRecord.getId(), imagesBase64.size());
        } catch (Exception e) {
            logger.error("睡眠截图识别失败 - sleepRecordId: {}, 错误: {}", sleepRecord.getId(), e.getMessage());
        }
    }

    /**
     * 清理备注中由 AI 截图分析生成的旧内容，保留用户手动输入的备注。
     */
    private String cleanOldAiNotes(String notes) {
        if (notes == null || notes.isEmpty()) {
            return "";
        }
        int screenshotIndex = notes.indexOf("[截图提取]");
        int otherIndex = notes.indexOf("[其他]");
        int aiStart = -1;
        if (screenshotIndex != -1 && otherIndex != -1) {
            aiStart = Math.min(screenshotIndex, otherIndex);
        } else if (screenshotIndex != -1) {
            aiStart = screenshotIndex;
        } else if (otherIndex != -1) {
            aiStart = otherIndex;
        }

        if (aiStart == -1) {
            return notes;
        }

        String cleaned = notes.substring(0, aiStart);
        if (cleaned.endsWith(" | ")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }

    private String toJsonString(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":");
            Object val = entry.getValue();
            if (val instanceof String) {
                sb.append("\"").append(val).append("\"");
            } else {
                sb.append(val);
            }
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}