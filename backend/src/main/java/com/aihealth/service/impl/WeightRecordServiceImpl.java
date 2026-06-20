package com.aihealth.service.impl;

import com.aihealth.entity.WeightRecord;
import com.aihealth.repository.WeightRecordRepository;
import com.aihealth.service.WeightRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

@Service
@Transactional(readOnly = true)
public class WeightRecordServiceImpl implements WeightRecordService {
    
    private static final Logger logger = LoggerFactory.getLogger(WeightRecordServiceImpl.class);
    
    private final WeightRecordRepository weightRecordRepository;
    
    public WeightRecordServiceImpl(WeightRecordRepository weightRecordRepository) {
        this.weightRecordRepository = weightRecordRepository;
    }
    
    @Override
    @Transactional
    public WeightRecord saveWeightRecord(WeightRecord weightRecord) {
        try {
            if (weightRecord == null) {
                logger.error("体重记录为null");
                throw new IllegalArgumentException("Weight record cannot be null");
            }
            logger.info("保存体重记录，用户: {}", weightRecord.getUsername());
            WeightRecord savedRecord = weightRecordRepository.save(weightRecord);
            logger.info("体重记录保存成功，ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            logger.error("保存体重记录失败: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<WeightRecord> getWeightRecordsByUsername(String username) {
        try {
            if (username == null) {
                return new ArrayList<>();
            }
            return weightRecordRepository.findByUsernameOrderByRecordDateDesc(username);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<WeightRecord> getWeightRecordsByUsernameAndDateRange(String username, String startDate, String endDate) {
        try {
            if (username == null || startDate == null || endDate == null) {
                return new ArrayList<>();
            }
            // 解析日期时间字符串为 LocalDateTime
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime start = LocalDateTime.parse(startDate, formatter);
            LocalDateTime end = LocalDateTime.parse(endDate, formatter);
            return weightRecordRepository.findByUsernameAndDateRange(username, start, end);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional
    public void deleteWeightRecord(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        weightRecordRepository.deleteById(id);
    }
    
    @Override
    public WeightRecord getWeightRecordById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        return weightRecordRepository.findById(id).orElse(null);
    }
    
    @Override
    @Transactional
    public void batchDeleteWeightRecords(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        weightRecordRepository.deleteAllById(ids);
    }
}