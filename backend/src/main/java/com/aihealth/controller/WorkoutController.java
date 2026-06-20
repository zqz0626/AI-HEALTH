package com.aihealth.controller;

import com.aihealth.entity.Workout;
import com.aihealth.entity.WorkoutPhoto;
import com.aihealth.entity.WorkoutItem;
import com.aihealth.service.WorkoutService;
import com.aihealth.util.ResponseBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/workouts")
public class WorkoutController {

    @Autowired
    private WorkoutService workoutService;

    private final ResponseBuilder responseBuilder = new ResponseBuilder(new com.aihealth.util.PhotoConverter());

    @GetMapping
    public List<Map<String, Object>> getWorkouts(@RequestParam("username") String username,
                                               @RequestParam(value = "year", required = false) Integer year,
                                               @RequestParam(value = "month", required = false) Integer month) {
        List<Workout> records;
        if (year != null && month != null) {
            records = workoutService.getWorkoutsByUsernameAndMonth(username, year, month);
        } else {
            records = workoutService.getWorkoutsByUsername(username);
        }
        return records.stream().map(this::convertWorkout).collect(Collectors.toList());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> addWorkout(@RequestParam("recordName") String recordName,
                                         @RequestParam("recordTime") String recordTime,
                                         @RequestParam("caloriesBurned") String caloriesBurned,
                                         @RequestParam("notes") String notes,
                                         @RequestParam("username") String username,
                                         @RequestParam("exerciseItems") String exerciseItemsJson,
                                         @RequestParam(value = "photos", required = false) MultipartFile[] photos,
                                         @RequestParam(value = "enableAi", defaultValue = "true") Boolean enableAi) {
        Workout workout = new Workout();
        workout.setRecordName(recordName);
        // 解析日期时间字符串为 LocalDateTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime recordDateTime = LocalDateTime.parse(recordTime, formatter);
        workout.setRecordTime(recordDateTime);
        workout.setCaloriesBurned(caloriesBurned);
        workout.setNotes(notes);
        workout.setUsername(username);

        // 处理运动项数据
        if (exerciseItemsJson != null && !exerciseItemsJson.isEmpty()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                List<WorkoutItem> exerciseItems = objectMapper.readValue(exerciseItemsJson, new TypeReference<List<WorkoutItem>>() {});
                workout.setExerciseItems(exerciseItems);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 处理多张图片上传
        if (photos != null && photos.length > 0) {
            try {
                // 检查是否有实际的文件
                boolean hasFiles = false;
                for (MultipartFile photo : photos) {
                    if (!photo.isEmpty()) {
                        hasFiles = true;
                        break;
                    }
                }
                
                if (hasFiles) {
                    // 存储所有图片到 WorkoutPhoto 表
                    List<WorkoutPhoto> workoutPhotos = new ArrayList<>();
                    for (MultipartFile photo : photos) {
                        if (!photo.isEmpty()) {
                            // 创建 WorkoutPhoto 实体
                            WorkoutPhoto workoutPhoto = new WorkoutPhoto();
                            workoutPhoto.setWorkout(workout);
                            workoutPhoto.setPhotoData(photo.getBytes());
                            workoutPhoto.setFilename(photo.getOriginalFilename());
                            workoutPhoto.setContentType(photo.getContentType());
                            workoutPhotos.add(workoutPhoto);
                        }
                    }

                    // 设置图片列表
                    if (!workoutPhotos.isEmpty()) {
                        workout.setPhotos(workoutPhotos);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        Workout savedWorkout = workoutService.addWorkout(workout, enableAi);
        return convertWorkout(savedWorkout);
    }

    @DeleteMapping("/{id}")
    public void deleteWorkout(@PathVariable("id") Long id) {
        workoutService.deleteWorkout(id);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> updateWorkout(@PathVariable("id") Long id,
                                           @RequestParam("recordName") String recordName,
                                           @RequestParam("recordTime") String recordTime,
                                           @RequestParam("caloriesBurned") String caloriesBurned,
                                           @RequestParam("notes") String notes,
                                           @RequestParam("exerciseItems") String exerciseItemsJson,
                                           @RequestParam(value = "photos", required = false) MultipartFile[] photos,
                                           @RequestParam(value = "enableAi", defaultValue = "true") Boolean enableAi) {
        Workout workout = workoutService.getWorkoutById(id);
        if (workout == null) {
            throw new RuntimeException("Workout not found");
        }

        workout.setRecordName(recordName);
        // 解析日期时间字符串为 LocalDateTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime recordDateTime = LocalDateTime.parse(recordTime, formatter);
        workout.setRecordTime(recordDateTime);
        workout.setCaloriesBurned(caloriesBurned);
        workout.setNotes(notes);

        // 处理运动项数据
        if (exerciseItemsJson != null && !exerciseItemsJson.isEmpty()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                List<WorkoutItem> exerciseItems = objectMapper.readValue(exerciseItemsJson, new TypeReference<List<WorkoutItem>>() {});
                workout.setExerciseItems(exerciseItems);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 处理多张图片上传
        try {
            // 处理所有上传的图片（包括新上传的和转换后的原有图片）
            List<WorkoutPhoto> workoutPhotos = new ArrayList<>();
            
            // 处理上传的图片
            if (photos != null && photos.length > 0) {
                for (MultipartFile photo : photos) {
                    if (!photo.isEmpty()) {
                        // 创建 WorkoutPhoto 实体
                        WorkoutPhoto workoutPhoto = new WorkoutPhoto();
                        workoutPhoto.setWorkout(workout);
                        workoutPhoto.setPhotoData(photo.getBytes());
                        workoutPhoto.setFilename(photo.getOriginalFilename());
                        workoutPhoto.setContentType(photo.getContentType());
                        workoutPhotos.add(workoutPhoto);
                    }
                }
            }
            
            // 设置图片列表
            if (!workoutPhotos.isEmpty()) {
                workout.setPhotos(workoutPhotos);
            } else {
                // 如果没有图片，设置空列表而不是null，避免Hibernate级联删除错误
                workout.setPhotos(new ArrayList<>());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Workout updatedWorkout = workoutService.updateWorkout(workout, enableAi);
        return convertWorkout(updatedWorkout);
    }

    @DeleteMapping("/batch-delete")
    public void batchDeleteWorkouts(@RequestBody List<Long> ids) {
        workoutService.batchDeleteWorkouts(ids);
    }

    @PostMapping("/{id}/favorite")
    public Map<String, Object> toggleFavorite(@PathVariable("id") Long id, @RequestBody FavoriteRequest request) {
        Workout workout = workoutService.getWorkoutById(id);
        if (workout != null) {
            workout.setFavorited(request.isFavorited());
            Workout updatedWorkout = workoutService.updateWorkout(workout);
            return convertWorkout(updatedWorkout);
        }
        return null;
    }
    
    public static class FavoriteRequest {
        private boolean favorited;
        
        public boolean isFavorited() {
            return favorited;
        }
        
        public void setFavorited(boolean favorited) {
            this.favorited = favorited;
        }
    }

    // 转换 Workout 对象为适合 JSON 序列化的 Map
    private Map<String, Object> convertWorkout(Workout record) {
        Map<String, Object> result = responseBuilder.createBaseResponse();
        result.put("id", record.getId());
        result.put("username", record.getUsername());
        result.put("recordName", record.getRecordName());
        result.put("recordTime", record.getRecordTime());
        result.put("caloriesBurned", record.getCaloriesBurned());
        result.put("notes", record.getNotes());
        result.put("favorited", record.isFavorited());
        result.put("exerciseItems", record.getExerciseItems());

        // 使用工具类处理图片数据
        responseBuilder.addPhotosToResponse(result, record.getPhotos(), WorkoutPhoto::getPhotoData);

        return result;
    }
}
