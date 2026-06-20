package com.aihealth.service.impl;

import com.aihealth.entity.Workout;
import com.aihealth.entity.WorkoutItem;
import com.aihealth.service.WorkoutService;
import com.aihealth.service.WorkoutSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkoutSummaryServiceImpl implements WorkoutSummaryService {

    @Autowired
    private WorkoutService workoutService;

    @Override
    public Map<String, Object> getWorkoutSummary(String username, String startDate, String endDate) {
        // 获取日期范围内的所有运动记录
        List<Workout> records = workoutService.getWorkoutsByUsernameAndDateRange(username, startDate, endDate);

        // 统计信息
        int totalRecords = records != null ? records.size() : 0;
        int totalCalories = 0;
        int totalDuration = 0;
        List<Map<String, Object>> dailyRecords = new ArrayList<>();

        // 按日期分组统计
        Map<String, List<Workout>> recordsByDate = new HashMap<>();
        if (records != null) {
            for (Workout record : records) {
                // 提取日期部分（YYYY-MM-DD）
                if (record != null && record.getRecordTime() != null) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String date = record.getRecordTime().format(formatter);
                    if (!recordsByDate.containsKey(date)) {
                        recordsByDate.put(date, new ArrayList<>());
                    }
                    recordsByDate.get(date).add(record);
                }
            }
        }

        // 处理每天的记录 - 按日期排序
        List<String> sortedDates = new ArrayList<>(recordsByDate.keySet());
        sortedDates.sort(String::compareTo);
        
        for (String date : sortedDates) {
            List<Workout> dayRecords = recordsByDate.get(date);

            Map<String, Object> daySummary = new HashMap<>();
            daySummary.put("date", date);
            daySummary.put("recordCount", dayRecords.size());

            List<Map<String, Object>> workouts = new ArrayList<>();
            int dayCalories = 0;
            int dayDuration = 0;

            for (Workout record : dayRecords) {
                Map<String, Object> workout = new HashMap<>();
                workout.put("recordName", record.getRecordName());
                workout.put("recordTime", record.getRecordTime());

                // 提取运动项
                List<Map<String, Object>> exerciseItems = new ArrayList<>();
                if (record.getExerciseItems() != null) {
                    for (WorkoutItem item : record.getExerciseItems()) {
                        Map<String, Object> exerciseItem = new HashMap<>();
                        exerciseItem.put("exerciseType", item.getExerciseType());
                        exerciseItem.put("measurement", item.getMeasurement());
                        exerciseItem.put("calories", item.getCalories());
                        exerciseItems.add(exerciseItem);
                    }
                }
                workout.put("exerciseItems", exerciseItems);

                // 计算卡路里
                int workoutCalories = 0;
                if (record.getCaloriesBurned() != null && !record.getCaloriesBurned().isEmpty()) {
                    try {
                        workoutCalories = (int) Math.round(Double.parseDouble(record.getCaloriesBurned()));
                    } catch (NumberFormatException e) {
                        // 忽略无效的卡路里值
                    }
                }
                workout.put("caloriesBurned", workoutCalories);
                workouts.add(workout);

                dayCalories += workoutCalories;
                totalCalories += workoutCalories;
            }

            daySummary.put("workouts", workouts);
            daySummary.put("totalCalories", dayCalories);
            daySummary.put("totalDuration", dayDuration);
            dailyRecords.add(daySummary);
        }

        // 构建返回结果
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRecords", totalRecords);
        summary.put("totalCalories", totalCalories);
        summary.put("totalDuration", totalDuration);
        summary.put("dailyRecords", dailyRecords);

        return summary;
    }
}
