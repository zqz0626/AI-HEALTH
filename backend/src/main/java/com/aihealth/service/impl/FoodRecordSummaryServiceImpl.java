package com.aihealth.service.impl;

import com.aihealth.entity.FoodRecord;
import com.aihealth.entity.FoodItem;
import com.aihealth.service.FoodRecordService;
import com.aihealth.service.FoodRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FoodRecordSummaryServiceImpl implements FoodRecordSummaryService {

    @Autowired
    private FoodRecordService foodRecordService;

    @Override
    public Map<String, Object> getFoodRecordSummary(String username, String startDate, String endDate) {
        // 获取日期范围内的所有饮食记录
        List<FoodRecord> records = foodRecordService.getFoodRecordsByUsernameAndDateRange(username, startDate, endDate);
        
        // 统计信息
        int totalRecords = records != null ? records.size() : 0;
        int totalCalories = 0;
        List<Map<String, Object>> dailyRecords = new ArrayList<>();
        
        if (records != null && !records.isEmpty()) {
            // 按日期分组统计
            Map<String, List<FoodRecord>> recordsByDate = new HashMap<>();
            for (FoodRecord record : records) {
                if (record == null) {
                    continue;
                }
                // 提取日期部分（YYYY-MM-DD）
                if (record.getRecordTime() != null) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String date = record.getRecordTime().format(formatter);
                    if (!recordsByDate.containsKey(date)) {
                        recordsByDate.put(date, new ArrayList<>());
                    }
                    recordsByDate.get(date).add(record);
                }
            }
            
            // 处理每天的记录 - 按日期排序
            List<String> sortedDates = new ArrayList<>(recordsByDate.keySet());
            sortedDates.sort(String::compareTo);
            
            for (String date : sortedDates) {
                List<FoodRecord> dayRecords = recordsByDate.get(date);
                
                Map<String, Object> daySummary = new HashMap<>();
                daySummary.put("date", date);
                daySummary.put("recordCount", dayRecords.size());
                
                List<Map<String, Object>> meals = new ArrayList<>();
                int dayCalories = 0;
                
                double dayCarbs = 0, dayProtein = 0, dayFat = 0;
                
                for (FoodRecord record : dayRecords) {
                    Map<String, Object> meal = new HashMap<>();
                    meal.put("mealType", record.getMealType() != null ? record.getMealType() : "未知");
                    meal.put("recordTime", record.getRecordTime() != null ? record.getRecordTime() : "");
                    
                    // 提取食物项
                    List<Map<String, Object>> foodItems = new ArrayList<>();
                    if (record.getFoodItems() != null) {
                        for (FoodItem item : record.getFoodItems()) {
                            if (item == null) continue;
                            Map<String, Object> foodItem = new HashMap<>();
                            foodItem.put("name", item.getName() != null ? item.getName() : "未知");
                            foodItem.put("amount", item.getAmount() != null ? item.getAmount() : "");
                            foodItems.add(foodItem);
                        }
                    }
                    meal.put("foodItems", foodItems);
                    
                    // 计算卡路里
                    int mealCalories = 0;
                    if (record.getCalories() != null && !record.getCalories().isEmpty()) {
                        try {
                            mealCalories = (int) Math.round(Double.parseDouble(record.getCalories()));
                        } catch (NumberFormatException e) {
                            // 忽略无效的卡路里值
                        }
                    }
                    meal.put("calories", mealCalories);
                    
                    // 添加营养数据
                    double carbs = record.getTotalCarbs() != null ? record.getTotalCarbs() : 0;
                    double protein = record.getTotalProtein() != null ? record.getTotalProtein() : 0;
                    double fat = record.getTotalFat() != null ? record.getTotalFat() : 0;
                    meal.put("totalCarbs", carbs);
                    meal.put("totalProtein", protein);
                    meal.put("totalFat", fat);
                    meals.add(meal);
                    
                    dayCalories += mealCalories;
                    totalCalories += mealCalories;
                    dayCarbs += carbs;
                    dayProtein += protein;
                    dayFat += fat;
                }
                
                daySummary.put("meals", meals);
                daySummary.put("totalCalories", dayCalories);
                dailyRecords.add(daySummary);
            }
        }
        
        // 构建返回结果
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRecords", totalRecords);
        summary.put("totalCalories", totalCalories);
        summary.put("dailyRecords", dailyRecords);
        
        return summary;
    }
}
