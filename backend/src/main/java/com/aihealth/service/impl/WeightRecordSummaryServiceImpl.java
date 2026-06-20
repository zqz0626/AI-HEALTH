package com.aihealth.service.impl;

import com.aihealth.entity.WeightRecord;
import com.aihealth.service.WeightRecordService;
import com.aihealth.service.WeightRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WeightRecordSummaryServiceImpl implements WeightRecordSummaryService {

    @Autowired
    private WeightRecordService weightRecordService;

    @Override
    public Map<String, Object> getWeightRecordSummary(String username, String startDate, String endDate) {
        List<WeightRecord> records = weightRecordService.getWeightRecordsByUsernameAndDateRange(username, startDate, endDate);
        
        int totalRecords = records != null ? records.size() : 0;
        List<Map<String, Object>> dailyRecords = new ArrayList<>();
        
        if (records != null && !records.isEmpty()) {
            Map<String, List<WeightRecord>> recordsByDate = new HashMap<>();
            for (WeightRecord record : records) {
                if (record == null || record.getRecordDate() == null) {
                    continue;
                }
                // 只使用日期部分，不包含时间，确保按天分组
                String date = record.getRecordDate().toLocalDate().toString();
                if (!recordsByDate.containsKey(date)) {
                    recordsByDate.put(date, new ArrayList<>());
                }
                recordsByDate.get(date).add(record);
            }
            
            // 处理每天的记录 - 按日期排序
            List<String> sortedDates = new ArrayList<>(recordsByDate.keySet());
            sortedDates.sort(String::compareTo);
            
            for (String date : sortedDates) {
                List<WeightRecord> dayRecords = recordsByDate.get(date);
                
                Map<String, Object> daySummary = new HashMap<>();
                daySummary.put("date", date);
                daySummary.put("recordCount", dayRecords.size());
                
                double minWeight = Double.MAX_VALUE;
                double maxWeight = Double.MIN_VALUE;
                double totalWeight = 0;
                int validRecords = 0;
                
                for (WeightRecord record : dayRecords) {
                    double weight = record.getWeight();
                    if (weight < minWeight) minWeight = weight;
                    if (weight > maxWeight) maxWeight = weight;
                    totalWeight += weight;
                    validRecords++;
                }
                
                if (validRecords > 0) {
                    daySummary.put("minWeight", minWeight);
                    daySummary.put("maxWeight", maxWeight);
                    daySummary.put("avgWeight", totalWeight / validRecords);
                } else {
                    daySummary.put("minWeight", 0);
                    daySummary.put("maxWeight", 0);
                    daySummary.put("avgWeight", 0);
                }
                
                // 转换为简单记录，避免循环引用并添加排序字段
                List<Map<String, Object>> simpleRecords = new ArrayList<>();
                for (WeightRecord record : dayRecords) {
                    Map<String, Object> simpleRecord = new HashMap<>();
                    simpleRecord.put("id", record.getId());
                    simpleRecord.put("weight", record.getWeight());
                    simpleRecord.put("recordDate", record.getRecordDate().toString());
                    // 使用日期排序
                    simpleRecord.put("sortTime", record.getRecordDate().toString());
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
