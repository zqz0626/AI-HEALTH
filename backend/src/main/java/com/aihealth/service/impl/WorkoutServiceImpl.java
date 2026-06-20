package com.aihealth.service.impl;

import com.aihealth.entity.Workout;
import com.aihealth.entity.WorkoutItem;
import com.aihealth.entity.WorkoutPhoto;
import com.aihealth.repository.WorkoutRepository;
import com.aihealth.service.ScreenshotAnalysisService;
import com.aihealth.service.WorkoutService;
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
public class WorkoutServiceImpl implements WorkoutService {

    private static final Logger logger = LoggerFactory.getLogger(WorkoutServiceImpl.class);

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private ScreenshotAnalysisService screenshotAnalysisService;

    @Override
    public List<Workout> getWorkoutsByUsernameAndMonth(String username, int year, int month) {
        try {
            java.time.LocalDateTime startDate = java.time.LocalDateTime.of(year, month, 1, 0, 0);
            java.time.LocalDateTime endDate = startDate.plusMonths(1);
            List<Workout> records = workoutRepository.findByUsernameAndRecordDatePrefix(username, startDate, endDate);
            for (Workout record : records) {
                Hibernate.initialize(record.getExerciseItems());
                Hibernate.initialize(record.getPhotos());
            }
            return records;
        } catch (Exception e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    @Override
    public List<Workout> getWorkoutsByUsername(String username) {
        List<Workout> records = workoutRepository.findByUsername(username);
        for (Workout record : records) {
            Hibernate.initialize(record.getExerciseItems());
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }

    @Override
    public List<Workout> getWorkoutsByUsernameAndDateRange(String username, String startDate, String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime start = LocalDateTime.parse(startDate, formatter);
        LocalDateTime end = LocalDateTime.parse(endDate, formatter);
        List<Workout> records = workoutRepository.findByUsernameAndRecordTimeBetween(username, start, end);
        for (Workout record : records) {
            Hibernate.initialize(record.getExerciseItems());
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }

    @Override
    @Transactional
    public Workout addWorkout(Workout workout) {
        return addWorkout(workout, false); // 默认关闭AI分析
    }

    @Override
    @Transactional
    public Workout addWorkout(Workout workout, boolean enableAi) {
        if (workout != null) {
            // 过滤掉空名称的运动项
            if (workout.getExerciseItems() != null) {
                workout.getExerciseItems().removeIf(item -> item.getExerciseType() == null || item.getExerciseType().trim().isEmpty());
            }
            Workout saved = workoutRepository.save(workout);
            
            // 根据 enableAi 参数决定是否调用AI识别
            if (enableAi) {
                triggerScreenshotAnalysis(saved);
            }
            
            return saved;
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteWorkout(Long id) {
        if (id != null) {
            workoutRepository.deleteById(id);
        }
    }

    @Override
    @Transactional
    public Workout updateWorkout(Workout workout) {
        return updateWorkout(workout, false); // 默认关闭AI分析
    }

    @Override
    @Transactional
    public Workout updateWorkout(Workout workout, boolean enableAi) {
        if (workout != null) {
            // 过滤掉空名称的运动项
            if (workout.getExerciseItems() != null && Hibernate.isInitialized(workout.getExerciseItems())) {
                workout.getExerciseItems().removeIf(item -> item.getExerciseType() == null || item.getExerciseType().trim().isEmpty());
            }
            Workout saved = workoutRepository.save(workout);
            
            // 根据 enableAi 参数决定是否调用AI识别
            if (enableAi && saved.getPhotos() != null && !saved.getPhotos().isEmpty()) {
                triggerScreenshotAnalysis(saved);
            }
            
            return saved;
        }
        return null;
    }

    @Override
    @Transactional
    public void batchDeleteWorkouts(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            workoutRepository.deleteAllById(ids);
        }
    }

    @Override
    public Workout getWorkoutById(Long id) {
        if (id != null) {
            return workoutRepository.findById(id).orElse(null);
        }
        return null;
    }

    /**
     * 同步触发截图识别，将识别结果反写到运动记录（替代更新）
     * 逐张识别每张截图，每张图生成一个运动项
     */
    @Transactional
    public void triggerScreenshotAnalysis(Workout workout) {
        if (workout == null || workout.getPhotos() == null || workout.getPhotos().isEmpty()) {
            return;
        }
        try {
            // 清空旧的运动项，准备重新填充
            List<WorkoutItem> newItems = new ArrayList<>();
            long totalCalories = 0;
            StringBuilder allNotesUpdate = new StringBuilder();
            List<Map<String, Object>> allScreenshotData = new ArrayList<>();

            int imageIndex = 0;
            for (WorkoutPhoto photo : workout.getPhotos()) {
                if (photo.getPhotoData() == null || photo.getPhotoData().length == 0) {
                    continue;
                }

                String imageBase64 = java.util.Base64.getEncoder().encodeToString(photo.getPhotoData());
                String contentType = photo.getContentType() != null ? photo.getContentType() : "image/jpeg";

                Map<String, Object> result = screenshotAnalysisService.analyzeScreenshot(imageBase64, contentType, "workout");
                Map<String, Object> data = (Map<String, Object>) result.get("structuredData");
                String extraNotes = (String) result.get("extraNotes");

                if (data == null || data.isEmpty()) {
                    continue;
                }

                allScreenshotData.add(data);

                Object exerciseType = data.get("exerciseType");
                Object duration = data.get("duration");
                Object distance = data.get("distance");
                Object calories = data.get("calories");
                Object avgHeartRate = data.get("avgHeartRate");
                Object pace = data.get("pace");
                Object cadence = data.get("cadence");

                // 汇总卡路里
                if (calories != null) {
                    double caloriesValue = calories instanceof Number ? ((Number) calories).doubleValue() : Double.parseDouble(calories.toString());
                    totalCalories += Math.round(caloriesValue);
                }

                // 每张图生成一个运动项
                if (exerciseType != null) {
                    WorkoutItem item = new WorkoutItem();
                    item.setExerciseType(String.valueOf(exerciseType));

                    StringBuilder measurement = new StringBuilder();
                    if (duration != null) {
                        measurement.append(duration).append("分钟");
                    }
                    if (distance != null) {
                        if (measurement.length() > 0) measurement.append("，");
                        measurement.append(distance).append("公里");
                    }
                    if (pace != null) {
                        if (measurement.length() > 0) measurement.append("，");
                        measurement.append("配速").append(pace);
                    }
                    item.setMeasurement(measurement.toString());

                    if (calories != null) {
                        double caloriesValue = calories instanceof Number ? ((Number) calories).doubleValue() : Double.parseDouble(calories.toString());
                        item.setCalories(String.valueOf(Math.round(caloriesValue)));
                    }

                    newItems.add(item);
                }

                // 构建当前图片的备注信息
                StringBuilder notesUpdate = new StringBuilder();
                notesUpdate.append("[截图").append(++imageIndex).append("提取] ");
                if (duration != null) {
                    notesUpdate.append("时长:").append(duration).append("分钟; ");
                }
                if (distance != null) {
                    notesUpdate.append("距离:").append(distance).append("公里; ");
                }
                if (avgHeartRate != null) {
                    notesUpdate.append("平均心率:").append(avgHeartRate).append("; ");
                }
                if (pace != null) {
                    notesUpdate.append("配速:").append(pace).append("; ");
                }
                if (cadence != null) {
                    notesUpdate.append("步频:").append(cadence).append("; ");
                }
                if (extraNotes != null && !extraNotes.isEmpty()) {
                    notesUpdate.append("[其他] ").append(extraNotes);
                }

                if (allNotesUpdate.length() > 0) {
                    allNotesUpdate.append(" | ");
                }
                allNotesUpdate.append(notesUpdate);
            }

            // 回填运动项列表和总卡路里
            workout.setExerciseItems(newItems);
            workout.setCaloriesBurned(String.valueOf(totalCalories));

            // 追加备注到原有内容
            String existingNotes = workout.getNotes() != null ? workout.getNotes() : "";
            if (allNotesUpdate.length() > 0) {
                String prefix = existingNotes.isEmpty() ? "" : " | ";
                workout.setNotes(existingNotes + prefix + allNotesUpdate.toString());
            }

            // 存储所有提取的JSON数据
            if (!allScreenshotData.isEmpty()) {
                workout.setScreenshotData(toJsonString(allScreenshotData));
            }

            workoutRepository.save(workout);
            logger.info("运动截图识别完成并回填 - workoutId: {}", workout.getId());
        } catch (Exception e) {
            logger.error("运动截图识别失败 - workoutId: {}, 错误: {}", workout.getId(), e.getMessage());
        }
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

    private String toJsonString(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Map<String, Object> map : list) {
            if (!first) sb.append(",");
            sb.append(toJsonString(map));
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }
}