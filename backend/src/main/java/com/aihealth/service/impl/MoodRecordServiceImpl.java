package com.aihealth.service.impl;

import com.aihealth.entity.MoodRecord;
import com.aihealth.entity.MoodPhoto;
import com.aihealth.repository.MoodRecordRepository;
import com.aihealth.service.MoodRecordService;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Transactional(readOnly = true)
public class MoodRecordServiceImpl implements MoodRecordService {
    private static final Logger logger = LoggerFactory.getLogger(MoodRecordServiceImpl.class);
    
    @Autowired
    private MoodRecordRepository moodRecordRepository;


    @Override
    @Transactional
    public MoodRecord saveMoodRecord(MoodRecord moodRecord) {
        logger.info("保存情绪记录，用户: {}", moodRecord.getUsername());
        try {
            MoodRecord savedRecord = moodRecordRepository.save(moodRecord);
            logger.info("情绪记录保存成功，ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            logger.error("保存情绪记录失败: {}", e.getMessage(), e);
            throw e;
        }
    }


    @Override
    public List<MoodRecord> getMoodRecordsByUsername(String username) {
        List<MoodRecord> records = moodRecordRepository.findByUsername(username);
        for (MoodRecord record : records) {
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }

    @Override
    public List<MoodRecord> getMoodRecordsByUsernameAndDate(String username, String date) {
        java.time.LocalDateTime startDateTime = java.time.LocalDate.parse(date).atStartOfDay();
        java.time.LocalDateTime endDateTime = startDateTime.plusDays(1);
        List<MoodRecord> records = moodRecordRepository.findByUsernameAndRecordTimeBetween(username, startDateTime, endDateTime);
        for (MoodRecord record : records) {
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }
    
    @Override
    public List<MoodRecord> getMoodRecordsByUsernameAndDateRange(String username, String startDate, String endDate) {
        logger.info("获取情绪记录，用户: {}, 开始日期: {}, 结束日期: {}", username, startDate, endDate);
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime start = LocalDateTime.parse(startDate, formatter);
            LocalDateTime end = LocalDateTime.parse(endDate, formatter);
            logger.info("解析后的日期范围: 开始: {}, 结束: {}", start, end);
            List<MoodRecord> records = moodRecordRepository.findByUsernameAndDateRange(username, start, end);
            for (MoodRecord record : records) {
                Hibernate.initialize(record.getPhotos());
            }
            logger.info("获取到情绪记录数量: {}", records.size());
            return records;
        } catch (Exception e) {
            logger.error("获取情绪记录失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public void deleteMoodRecord(Long id) {
        if (id != null) {
            moodRecordRepository.deleteById(id);
        }
    }

    @Override
    @Transactional
    public MoodRecord addMoodRecord(MoodRecord moodRecord) {
        logger.info("添加情绪记录，用户: {}", moodRecord.getUsername());
        try {
            // 设置照片与情绪记录的关联
            if (moodRecord.getPhotos() != null) {
                logger.debug("设置照片关联，数量: {}", moodRecord.getPhotos().size());
                for (MoodPhoto photo : moodRecord.getPhotos()) {
                    photo.setMoodRecord(moodRecord);
                }
            }
            MoodRecord savedRecord = moodRecordRepository.save(moodRecord);
            logger.info("情绪记录添加成功，ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            logger.error("添加情绪记录失败: {}", e.getMessage(), e);
            throw new RuntimeException("添加情绪记录失败", e);
        }
    }

    @Override
    public MoodRecord getMoodRecordById(Long id) {
        if (id != null) {
            return moodRecordRepository.findById(id).orElse(null);
        }
        return null;
    }

    @Override
    @Transactional
    public MoodRecord updateMoodRecord(MoodRecord moodRecord) {
        logger.info("更新情绪记录，ID: {}", moodRecord.getId());
        try {
            // 设置照片与情绪记录的关联（仅在photos被修改时才处理）
            if (moodRecord.getPhotos() != null && Hibernate.isInitialized(moodRecord.getPhotos())) {
                logger.debug("设置照片关联，数量: {}", moodRecord.getPhotos().size());
                for (MoodPhoto photo : moodRecord.getPhotos()) {
                    photo.setMoodRecord(moodRecord);
                }
            }
            MoodRecord updatedRecord = moodRecordRepository.save(moodRecord);
            logger.info("情绪记录更新成功，ID: {}", updatedRecord.getId());
            return updatedRecord;
        } catch (Exception e) {
            logger.error("更新情绪记录失败: {}", e.getMessage(), e);
            throw new RuntimeException("更新情绪记录失败", e);
        }
    }

    @Override
    @Transactional
    public void deleteAllMoodRecords() {
        logger.info("删除所有情绪记录");
        try {
            moodRecordRepository.deleteAll();
            logger.info("删除所有情绪记录成功");
        } catch (Exception e) {
            logger.error("删除所有情绪记录失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public void batchDeleteMoodRecords(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            moodRecordRepository.deleteAllById(ids);
        }
    }
}