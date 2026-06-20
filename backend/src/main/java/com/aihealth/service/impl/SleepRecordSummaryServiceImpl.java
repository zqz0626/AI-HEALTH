package com.aihealth.service.impl;

import com.aihealth.entity.SleepRecord;
import com.aihealth.service.SleepRecordService;
import com.aihealth.service.SleepRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SleepRecordSummaryServiceImpl implements SleepRecordSummaryService {

    @Autowired
    private SleepRecordService sleepRecordService;

    @Override
    public Map<String, Object> getSleepRecordSummary(String username, String startDate, String endDate) {
        // 获取日期范围内的睡眠记录
        List<SleepRecord> records = sleepRecordService.getSleepRecordsByUsernameAndDateRange(username, startDate, endDate);

        // 统计信息
        int totalRecords = records != null ? records.size() : 0;
        double totalDuration = 0;
        Map<String, Integer> qualityCountMap = new HashMap<>(); // 统计每种睡眠质量的次数
        List<Map<String, Object>> dailyRecords = new ArrayList<>();

        // 按日期分组统计
        Map<String, List<SleepRecord>> recordsByDate = new HashMap<>();
        if (records != null) {
            for (SleepRecord record : records) {
                // 提取日期部分（YYYY-MM-DD）
                if (record != null && record.getSleepTime() != null) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String date = record.getSleepTime().format(formatter);
                    if (!recordsByDate.containsKey(date)) {
                        recordsByDate.put(date, new ArrayList<>());
                    }
                    recordsByDate.get(date).add(record);
                }
                
                // 统计整体睡眠质量
                if (record != null && record.getSleepQuality() != null && !record.getSleepQuality().isEmpty()) {
                    String quality = record.getSleepQuality();
                    qualityCountMap.put(quality, qualityCountMap.getOrDefault(quality, 0) + 1);
                }
            }
        }

        // 处理每天的记录 - 按日期排序
        List<String> sortedDates = new ArrayList<>(recordsByDate.keySet());
        sortedDates.sort(String::compareTo);
        
        for (String date : sortedDates) {
            List<SleepRecord> dayRecords = recordsByDate.get(date);

            Map<String, Object> daySummary = new HashMap<>();
            daySummary.put("date", date);
            daySummary.put("recordCount", dayRecords.size());

            List<Map<String, Object>> sleeps = new ArrayList<>();
            double dayDuration = 0;
            Map<String, Integer> dayQualityCountMap = new HashMap<>(); // 每天的睡眠质量统计

            for (SleepRecord record : dayRecords) {
                Map<String, Object> sleep = new HashMap<>();
                sleep.put("recordName", record.getRecordName());
                sleep.put("sleepTime", record.getSleepTime());
                sleep.put("wakeTime", record.getWakeTime());
                sleep.put("duration", record.getDuration());
                sleep.put("sleepQuality", record.getSleepQuality());
                sleeps.add(sleep);

                // 计算时长
                if (record.getDuration() != null && !record.getDuration().isEmpty()) {
                    try {
                        double duration = Double.parseDouble(record.getDuration());
                        dayDuration += duration;
                        totalDuration += duration;
                    } catch (NumberFormatException e) {
                        // 忽略无效的时长值
                    }
                }
                
                // 统计当天的睡眠质量
                if (record.getSleepQuality() != null && !record.getSleepQuality().isEmpty()) {
                    String quality = record.getSleepQuality();
                    dayQualityCountMap.put(quality, dayQualityCountMap.getOrDefault(quality, 0) + 1);
                }
            }

            daySummary.put("sleeps", sleeps);
            daySummary.put("totalDuration", dayDuration);
            daySummary.put("qualityCount", dayQualityCountMap); // 每天的质量统计
            dailyRecords.add(daySummary);
        }

        // 计算平均时长
        double avgDuration = totalRecords > 0 ? totalDuration / totalRecords : 0;
        
        // 构建返回结果
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRecords", totalRecords);
        summary.put("totalDuration", totalDuration);
        summary.put("avgDuration", avgDuration);
        summary.put("qualityCount", qualityCountMap); // 整体质量统计
        summary.put("dailyRecords", dailyRecords);

        return summary;
    }
}
