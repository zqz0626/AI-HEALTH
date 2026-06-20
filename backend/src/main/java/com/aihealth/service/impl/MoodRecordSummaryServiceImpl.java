package com.aihealth.service.impl;

import com.aihealth.entity.MoodRecord;
import com.aihealth.service.MoodRecordService;
import com.aihealth.service.MoodRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MoodRecordSummaryServiceImpl implements MoodRecordSummaryService {

    @Autowired
    private MoodRecordService moodRecordService;

    @Override
    public Map<String, Object> getMoodRecordSummary(String username, String startDate, String endDate) {
        List<MoodRecord> records = moodRecordService.getMoodRecordsByUsernameAndDateRange(username, startDate, endDate);
        
        int totalRecords = records != null ? records.size() : 0;
        List<Map<String, Object>> dailyRecords = new ArrayList<>();
        
        if (records != null && !records.isEmpty()) {
            Map<String, List<MoodRecord>> recordsByDate = new HashMap<>();
            for (MoodRecord record : records) {
                if (record == null || record.getRecordTime() == null) {
                    continue;
                }
                String date = record.getRecordTime().toLocalDate().toString();
                if (!recordsByDate.containsKey(date)) {
                    recordsByDate.put(date, new ArrayList<>());
                }
                recordsByDate.get(date).add(record);
            }
            
            // 处理每天的记录 - 按日期排序
            List<String> sortedDates = new ArrayList<>(recordsByDate.keySet());
            sortedDates.sort(String::compareTo);
            
            for (String date : sortedDates) {
                List<MoodRecord> dayRecords = recordsByDate.get(date);
                
                Map<String, Object> daySummary = new HashMap<>();
                daySummary.put("date", date);
                daySummary.put("recordCount", dayRecords.size());
                
                Map<String, Integer> moodCount = new HashMap<>();
                for (MoodRecord record : dayRecords) {
                    String mood = record.getMood();
                    if (mood == null || mood.isEmpty()) {
                        mood = "未知";
                    }
                    moodCount.put(mood, moodCount.getOrDefault(mood, 0) + 1);
                }
                
                String mostCommonMood = "";
                int maxCount = 0;
                for (Map.Entry<String, Integer> moodEntry : moodCount.entrySet()) {
                    if (moodEntry.getValue() > maxCount) {
                        maxCount = moodEntry.getValue();
                        mostCommonMood = moodEntry.getKey();
                    }
                }
                
                daySummary.put("mostCommonMood", mostCommonMood.isEmpty() ? "无" : mostCommonMood);
                daySummary.put("moodCount", moodCount);
                // 不返回完整的 records 对象，避免循环引用和大量数据传输
                // 只返回必要的基本信息
                List<Map<String, Object>> simpleRecords = new ArrayList<>();
                for (MoodRecord record : dayRecords) {
                    Map<String, Object> simpleRecord = new HashMap<>();
                    simpleRecord.put("id", record.getId());
                    simpleRecord.put("mood", record.getMood());
                    simpleRecord.put("recordTime", record.getRecordTime() != null ? record.getRecordTime().toString() : "");
                    simpleRecord.put("notes", record.getNotes());
                    simpleRecords.add(simpleRecord);
                }
                daySummary.put("records", simpleRecords);
                
                dailyRecords.add(daySummary);
            }
        }
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRecords", totalRecords);
        summary.put("dailyRecords", dailyRecords);
        
        return summary;
    }
}
