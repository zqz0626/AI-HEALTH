package com.aihealth.controller;

import com.aihealth.entity.FoodRecord;
import com.aihealth.entity.FoodItem;
import com.aihealth.entity.FoodPhoto;
import com.aihealth.service.FoodRecordService;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1/food-records")
public class FoodRecordController {

    private static final Logger logger = LoggerFactory.getLogger(FoodRecordController.class);

    @Autowired
    private FoodRecordService foodRecordService;

    private final ResponseBuilder responseBuilder = new ResponseBuilder(new com.aihealth.util.PhotoConverter());

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> addFoodRecord(@RequestParam("mealType") String mealType,
                                   @RequestParam("recordTime") String recordTime,
                                   @RequestParam("calories") String calories,
                                   @RequestParam(value = "totalCarbs", required = false) Double totalCarbs,
                                   @RequestParam(value = "totalProtein", required = false) Double totalProtein,
                                   @RequestParam(value = "totalFat", required = false) Double totalFat,
                                   @RequestParam("notes") String notes,
                                   @RequestParam("username") String username,
                                   @RequestParam("foodItems") String foodItemsJson,
                                   @RequestParam(value = "photos", required = false) MultipartFile[] photos,
                                   @RequestParam(value = "enableAi", defaultValue = "true") Boolean enableAi) {
        logger.info("接收到添加饮食记录请求，用户: {}", username);
        FoodRecord foodRecord = new FoodRecord();
        foodRecord.setMealType(mealType);
        // 解析日期字符串为 LocalDateTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime recordDateTime = LocalDateTime.parse(recordTime, formatter);
        foodRecord.setRecordTime(recordDateTime);
        foodRecord.setCalories(calories);
        foodRecord.setTotalCarbs(totalCarbs);
        foodRecord.setTotalProtein(totalProtein);
        foodRecord.setTotalFat(totalFat);
        foodRecord.setNotes(notes);
        foodRecord.setUsername(username);

        // 处理食物项数据
        if (foodItemsJson != null && !foodItemsJson.isEmpty()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                List<FoodItem> foodItems = objectMapper.readValue(foodItemsJson, new TypeReference<List<FoodItem>>() {});
                foodRecord.setFoodItems(foodItems);
                logger.info("处理食物项数据，数量: {}", foodItems.size());
            } catch (Exception e) {
                logger.error("处理食物项数据失败: {}", e.getMessage(), e);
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
                    // 存储所有图片到 FoodPhoto 表
                    List<FoodPhoto> foodPhotos = new ArrayList<>();
                    for (MultipartFile photo : photos) {
                        if (!photo.isEmpty()) {
                            // 创建 FoodPhoto 实体
                            FoodPhoto foodPhoto = new FoodPhoto();
                            foodPhoto.setFoodRecord(foodRecord);
                            foodPhoto.setPhotoData(photo.getBytes());
                            foodPhoto.setFilename(photo.getOriginalFilename());
                            foodPhoto.setContentType(photo.getContentType());
                            foodPhotos.add(foodPhoto);
                        }
                    }

                    // 设置图片列表
                    if (!foodPhotos.isEmpty()) {
                        foodRecord.setPhotos(foodPhotos);
                        logger.info("处理图片数据，数量: {}", foodPhotos.size());
                    }
                }
            } catch (Exception e) {
                logger.error("处理图片数据失败: {}", e.getMessage(), e);
                e.printStackTrace();
            }
        }

        FoodRecord savedRecord = foodRecordService.addFoodRecord(foodRecord, enableAi);
        logger.info("饮食记录添加成功，ID: {}", savedRecord.getId());
        return convertFoodRecord(savedRecord);
    }

    @GetMapping
    public List<Map<String, Object>> getFoodRecords(@RequestParam("username") String username,
                                          @RequestParam(value = "date", required = false) String date) {
        List<FoodRecord> records;
        if (date != null) {
            records = foodRecordService.getFoodRecordsByUsernameAndDate(username, date);
        } else {
            records = foodRecordService.getFoodRecordsByUsername(username);
        }
        
        // 转换记录，处理图片数据
        return records.stream().map(this::convertFoodRecord).collect(Collectors.toList());
    }
    
    // 转换 FoodRecord 对象为适合 JSON 序列化的 Map
    private Map<String, Object> convertFoodRecord(FoodRecord record) {
        Map<String, Object> result = responseBuilder.createBaseResponse();
        result.put("id", record.getId());
        result.put("username", record.getUsername());
        result.put("mealType", record.getMealType());
        result.put("recordTime", record.getRecordTime());
        result.put("calories", record.getCalories());
        result.put("totalCarbs", record.getTotalCarbs());
        result.put("totalProtein", record.getTotalProtein());
        result.put("totalFat", record.getTotalFat());
        result.put("notes", record.getNotes());
        result.put("favorited", record.isFavorited());
        result.put("foodItems", record.getFoodItems());

        // 使用工具类处理图片数据
        responseBuilder.addPhotosToResponse(result, record.getPhotos(), FoodPhoto::getPhotoData);

        return result;
    }

    @DeleteMapping("/{id}")
    public void deleteFoodRecord(@PathVariable("id") Long id) {
        foodRecordService.deleteFoodRecord(id);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> updateFoodRecord(@PathVariable("id") Long id,
                                     @RequestParam("mealType") String mealType,
                                     @RequestParam("recordTime") String recordTime,
                                     @RequestParam("calories") String calories,
                                     @RequestParam(value = "totalCarbs", required = false) Double totalCarbs,
                                     @RequestParam(value = "totalProtein", required = false) Double totalProtein,
                                     @RequestParam(value = "totalFat", required = false) Double totalFat,
                                     @RequestParam("notes") String notes,
                                     @RequestParam("foodItems") String foodItemsJson,
                                     @RequestParam(value = "photos", required = false) MultipartFile[] photos,
                                     @RequestParam(value = "enableAi", defaultValue = "true") Boolean enableAi) {
        FoodRecord foodRecord = foodRecordService.getFoodRecordById(id);
        if (foodRecord == null) {
            throw new RuntimeException("Food record not found");
        }

        foodRecord.setMealType(mealType);
        // 解析日期字符串为 LocalDateTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime recordDateTime = LocalDateTime.parse(recordTime, formatter);
        foodRecord.setRecordTime(recordDateTime);
        foodRecord.setCalories(calories);
        foodRecord.setTotalCarbs(totalCarbs);
        foodRecord.setTotalProtein(totalProtein);
        foodRecord.setTotalFat(totalFat);
        foodRecord.setNotes(notes);

        // 处理食物项数据
        if (foodItemsJson != null && !foodItemsJson.isEmpty()) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                List<FoodItem> foodItems = objectMapper.readValue(foodItemsJson, new TypeReference<List<FoodItem>>() {});
                // 使用正确的方式更新集合，避免Hibernate orphanRemoval问题
                if (foodRecord.getFoodItems() == null) {
                    foodRecord.setFoodItems(new ArrayList<>());
                } else {
                    foodRecord.getFoodItems().clear();
                }
                for (FoodItem item : foodItems) {
                    item.setFoodRecord(foodRecord);
                    foodRecord.getFoodItems().add(item);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 处理图片数据
        try {
            // 处理所有上传的图片
            List<FoodPhoto> foodPhotos = new ArrayList<>();
            
            // 处理上传的图片
            if (photos != null && photos.length > 0) {
                for (MultipartFile photo : photos) {
                    if (!photo.isEmpty()) {
                        // 创建 FoodPhoto 实体
                        FoodPhoto foodPhoto = new FoodPhoto();
                        foodPhoto.setFoodRecord(foodRecord);
                        foodPhoto.setPhotoData(photo.getBytes());
                        foodPhoto.setFilename(photo.getOriginalFilename());
                        foodPhoto.setContentType(photo.getContentType());
                        foodPhotos.add(foodPhoto);
                    }
                }
            }
            
            // 设置图片列表
            if (!foodPhotos.isEmpty()) {
                foodRecord.setPhotos(foodPhotos);
            } else {
                // 如果没有图片，设置空列表而不是null，避免Hibernate级联删除错误
                foodRecord.setPhotos(new ArrayList<>());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        FoodRecord updatedRecord = foodRecordService.updateFoodRecord(foodRecord, enableAi);
        return convertFoodRecord(updatedRecord);
    }

    @PostMapping("/{id}/favorite")
    public Map<String, Object> toggleFavorite(@PathVariable("id") Long id, @RequestBody FavoriteRequest request) {
        FoodRecord foodRecord = foodRecordService.getFoodRecordById(id);
        if (foodRecord != null) {
            foodRecord.setFavorited(request.isFavorited());
            FoodRecord updatedRecord = foodRecordService.saveFoodRecord(foodRecord);
            return convertFoodRecord(updatedRecord);
        }
        return null;
    }

    @DeleteMapping
    public void deleteAllFoodRecords() {
        foodRecordService.deleteAllFoodRecords();
    }

    @DeleteMapping("/batch-delete")
    public void batchDeleteFoodRecords(@RequestBody List<Long> ids) {
        foodRecordService.batchDeleteFoodRecords(ids);
    }

    // 内部类用于接收收藏状态请求
    static class FavoriteRequest {
        private boolean favorited;

        public FavoriteRequest() {
        }

        public FavoriteRequest(boolean favorited) {
            this.favorited = favorited;
        }

        public boolean isFavorited() {
            return favorited;
        }

        public void setFavorited(boolean favorited) {
            this.favorited = favorited;
        }
    }
    

}
