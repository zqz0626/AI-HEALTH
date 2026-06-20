package com.aihealth.service.impl;

import com.aihealth.entity.FoodRecord;
import com.aihealth.entity.FoodItem;
import com.aihealth.entity.FoodPhoto;
import com.aihealth.repository.FoodRecordRepository;
import com.aihealth.service.FoodImageRecognitionService;
import com.aihealth.service.FoodRecordService;
import com.aihealth.service.NutritionEstimationService;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

@Service
@Transactional(readOnly = true)
public class FoodRecordServiceImpl implements FoodRecordService {

    private static final Logger logger = LoggerFactory.getLogger(FoodRecordServiceImpl.class);

    @Autowired
    private FoodRecordRepository foodRecordRepository;

    @Autowired
    private FoodImageRecognitionService foodImageRecognitionService;

    @Autowired
    private NutritionEstimationService nutritionEstimationService;

    @Override
    @Transactional
    public FoodRecord saveFoodRecord(FoodRecord foodRecord) {
        logger.info("保存饮食记录，用户: {}", foodRecord.getUsername());
        try {
            FoodRecord savedRecord = foodRecordRepository.save(foodRecord);
            logger.info("饮食记录保存成功，ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            logger.error("保存饮食记录失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public FoodRecord addFoodRecord(FoodRecord foodRecord) {
        return addFoodRecord(foodRecord, false); // 默认关闭AI分析
    }

    @Override
    @Transactional
    public FoodRecord addFoodRecord(FoodRecord foodRecord, boolean enableAi) {
        logger.info("添加饮食记录，用户: {}, AI识别: {}", foodRecord.getUsername(), enableAi);
        try {
            // 过滤掉空名称的食物项
            if (foodRecord.getFoodItems() != null) {
                foodRecord.getFoodItems().removeIf(item -> item.getName() == null || item.getName().trim().isEmpty());
                logger.debug("过滤后食物项数量: {}", foodRecord.getFoodItems().size());
                // 设置食物项与饮食记录的关联
                for (FoodItem item : foodRecord.getFoodItems()) {
                    item.setFoodRecord(foodRecord);
                }
            }
            FoodRecord savedRecord = foodRecordRepository.save(foodRecord);
            
            // 根据 enableAi 参数决定是否调用AI识别
            if (enableAi) {
                triggerFoodImageRecognition(savedRecord);
            }
            
            triggerNutritionEstimation(savedRecord);
            logger.info("饮食记录添加成功，ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            logger.error("添加饮食记录失败: {}", e.getMessage(), e);
            throw new RuntimeException("添加饮食记录失败", e);
        }
    }

    @Override
    public List<FoodRecord> getFoodRecordsByUsername(String username) {
        List<FoodRecord> records = foodRecordRepository.findByUsername(username);
        // 在事务内初始化懒加载关联
        for (FoodRecord record : records) {
            Hibernate.initialize(record.getFoodItems());
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }

    @Override
    public List<FoodRecord> getFoodRecordsByUsernameAndDate(String username, String date) {
        // 日期格式为 YYYY-MM-DD
        try {
            // 解析日期字符串为 LocalDateTime，设置为当天的开始和结束时间
            java.time.LocalDateTime startDate = java.time.LocalDate.parse(date).atStartOfDay();
            java.time.LocalDateTime endDate = startDate.plusDays(1);
            List<FoodRecord> records = foodRecordRepository.findByUsernameAndRecordDatePrefix(username, startDate, endDate);
            for (FoodRecord record : records) {
                Hibernate.initialize(record.getFoodItems());
                Hibernate.initialize(record.getPhotos());
            }
            return records;
        } catch (Exception e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    @Override
    public List<FoodRecord> getFoodRecordsByUsernameAndDateRange(String username, String startDate, String endDate) {
        // 解析日期字符串为 LocalDateTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime start = LocalDateTime.parse(startDate, formatter);
        LocalDateTime end = LocalDateTime.parse(endDate, formatter);
        List<FoodRecord> records = foodRecordRepository.findByUsernameAndRecordTimeBetween(username, start, end);
        for (FoodRecord record : records) {
            Hibernate.initialize(record.getFoodItems());
            Hibernate.initialize(record.getPhotos());
        }
        return records;
    }

    @Override
    @Transactional
    public void deleteFoodRecord(Long id) {
        if (id != null) {
            // 先获取记录，以便删除相关图片
            FoodRecord record = foodRecordRepository.findById(id).orElse(null);
            if (record != null) {
                // 处理图片删除
            if (record.getPhotos() != null && !record.getPhotos().isEmpty()) {
                try {
                    // 由于图片现在存储在 FoodPhoto 表中，删除记录时会自动级联删除相关的 FoodPhoto 记录
                    // 不需要手动删除图片文件
                } catch (Exception e) {
                    e.printStackTrace();
                    // 图片处理失败不影响记录删除
                }
            }
                
                // 删除数据库记录
                foodRecordRepository.deleteById(id);
            }
        }
    }

    @Override
    @Transactional
    public FoodRecord updateFoodRecord(FoodRecord foodRecord) {
        return updateFoodRecord(foodRecord, false); // 默认关闭AI分析
    }

    @Override
    @Transactional
    public FoodRecord updateFoodRecord(FoodRecord foodRecord, boolean enableAi) {
        logger.info("更新饮食记录，ID: {}, AI识别: {}", foodRecord.getId(), enableAi);
        // 过滤掉空名称的食物项
        if (foodRecord.getFoodItems() != null && Hibernate.isInitialized(foodRecord.getFoodItems())) {
            foodRecord.getFoodItems().removeIf(item -> item.getName() == null || item.getName().trim().isEmpty());
            // 设置食物项与饮食记录的关联
            for (FoodItem item : foodRecord.getFoodItems()) {
                item.setFoodRecord(foodRecord);
            }
        }
        FoodRecord savedRecord = foodRecordRepository.save(foodRecord);
        
        // 根据 enableAi 参数决定是否调用AI识别
        if (enableAi && savedRecord.getPhotos() != null && !savedRecord.getPhotos().isEmpty()) {
            triggerFoodImageRecognition(savedRecord);
        }
        
        triggerNutritionEstimation(savedRecord);
        return savedRecord;
    }

    @Override
    public FoodRecord getFoodRecordById(Long id) {
        if (id != null) {
            return foodRecordRepository.findById(id).orElse(null);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteAllFoodRecords() {
        // 获取所有记录
        List<FoodRecord> allRecords = foodRecordRepository.findAll();
        
        // 处理每张记录的图片删除
            for (FoodRecord record : allRecords) {
                if (record.getPhotos() != null && !record.getPhotos().isEmpty()) {
                    try {
                        // 由于图片现在存储在 FoodPhoto 表中，删除记录时会自动级联删除相关的 FoodPhoto 记录
                        // 不需要手动删除图片文件
                    } catch (Exception e) {
                        e.printStackTrace();
                        // 图片处理失败不影响记录删除
                    }
                }
            }
        
        // 删除所有数据库记录
        foodRecordRepository.deleteAll();
    }

    @Override
    @Transactional
    public void batchDeleteFoodRecords(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            foodRecordRepository.deleteAllById(ids);
        }
    }

    /**
     * 异步触发营养数据估算（根据食物名称）
     * 仅当记录没有营养数据但有食物项时才执行
     */
    @Async
    public void triggerNutritionEstimation(FoodRecord foodRecord) {
        if (foodRecord == null || foodRecord.getFoodItems() == null || foodRecord.getFoodItems().isEmpty()) {
            return;
        }
        // 已有营养数据则跳过
        if (foodRecord.getTotalCarbs() != null || foodRecord.getTotalProtein() != null || foodRecord.getTotalFat() != null) {
            logger.debug("记录已有营养数据，跳过估算 - foodRecordId: {}", foodRecord.getId());
            return;
        }
        try {
            // 构建食物项列表传给AI
            List<Map<String, Object>> foodItems = new ArrayList<>();
            for (FoodItem item : foodRecord.getFoodItems()) {
                if (item.getName() != null && !item.getName().isEmpty()) {
                    Map<String, Object> fi = new HashMap<>();
                    fi.put("name", item.getName());
                    fi.put("amount", item.getAmount() != null ? item.getAmount() : "");
                    foodItems.add(fi);
                }
            }

            if (foodItems.isEmpty()) {
                return;
            }

            logger.info("触发营养估算 - foodRecordId: {}, 食物数: {}", foodRecord.getId(), foodItems.size());
            Map<String, Double> nutrition = nutritionEstimationService.estimateNutrition(foodItems);

            Double carbs = nutrition.get("totalCarbs");
            Double protein = nutrition.get("totalProtein");
            Double fat = nutrition.get("totalFat");

            if (carbs != null && carbs > 0) foodRecord.setTotalCarbs(carbs);
            if (protein != null && protein > 0) foodRecord.setTotalProtein(protein);
            if (fat != null && fat > 0) foodRecord.setTotalFat(fat);

            if (carbs != null && carbs > 0 || protein != null && protein > 0 || fat != null && fat > 0) {
                foodRecordRepository.save(foodRecord);
                logger.info("营养估算回填完成 - foodRecordId: {}, 碳水:{}, 蛋白:{}, 脂肪:{}",
                        foodRecord.getId(), carbs, protein, fat);
            }
        } catch (Exception e) {
            logger.error("营养估算异步回填失败 - foodRecordId: {}, 错误: {}", foodRecord.getId(), e.getMessage());
        }
    }

    /**
     * 异步触发食物照片识别（支持多张图片）
     */
    @Async
    public void triggerFoodImageRecognition(FoodRecord foodRecord) {
        if (foodRecord == null || foodRecord.getPhotos() == null || foodRecord.getPhotos().isEmpty()) {
            return;
        }
        try {
            // 收集所有图片的Base64和类型
            List<String> imagesBase64 = new ArrayList<>();
            List<String> contentTypes = new ArrayList<>();

            for (FoodPhoto photo : foodRecord.getPhotos()) {
                if (photo.getPhotoData() != null && photo.getPhotoData().length > 0) {
                    imagesBase64.add(java.util.Base64.getEncoder().encodeToString(photo.getPhotoData()));
                    contentTypes.add(photo.getContentType() != null ? photo.getContentType() : "image/jpeg");
                }
            }

            if (imagesBase64.isEmpty()) {
                return;
            }

            // 批量处理所有图片
            Map<String, Object> result;
            if (imagesBase64.size() == 1) {
                result = foodImageRecognitionService.recognizeFood(imagesBase64.get(0), contentTypes.get(0));
            } else {
                result = foodImageRecognitionService.recognizeFoods(imagesBase64, contentTypes);
            }

            List<Map<String, Object>> foodItems = (List<Map<String, Object>>) result.get("foodItems");
            String extraNotes = (String) result.get("extraNotes");
            Object totalCalories = result.get("totalCalories");
            Object totalCarbs = result.get("totalCarbs");
            Object totalProtein = result.get("totalProtein");
            Object totalFat = result.get("totalFat");

            if (foodItems != null && !foodItems.isEmpty()) {
                // 清空原有手动输入的食物项，用AI识别结果替换
                // 使用正确的方式更新集合，避免Hibernate orphanRemoval问题
                if (foodRecord.getFoodItems() == null) {
                    foodRecord.setFoodItems(new ArrayList<>());
                } else {
                    foodRecord.getFoodItems().clear();
                }
                for (Map<String, Object> fi : foodItems) {
                    FoodItem item = new FoodItem();
                    item.setName((String) fi.get("name"));
                    item.setAmount((String) fi.get("amount"));
                    item.setFoodRecord(foodRecord);
                    foodRecord.getFoodItems().add(item);
                }
            }

            // AI识别的数据参与数据填写，若无卡路里值则默认为0
            if (totalCalories != null && !totalCalories.toString().isEmpty()) {
                foodRecord.setCalories(String.valueOf(Math.round(toDouble(totalCalories))));
            } else {
                foodRecord.setCalories("0");
            }
            if (totalCarbs != null) {
                foodRecord.setTotalCarbs(toDouble(totalCarbs));
            }
            if (totalProtein != null) {
                foodRecord.setTotalProtein(toDouble(totalProtein));
            }
            if (totalFat != null) {
                foodRecord.setTotalFat(toDouble(totalFat));
            }

            StringBuilder notesUpdate = new StringBuilder("[AI识图] ");
            if (extraNotes != null && !extraNotes.isEmpty()) {
                notesUpdate.append(extraNotes);
            }

            String existingNotes = foodRecord.getNotes() != null ? foodRecord.getNotes() : "";
            if (existingNotes.isEmpty()) {
                foodRecord.setNotes(notesUpdate.toString());
            } else {
                foodRecord.setNotes(existingNotes + " | " + notesUpdate.toString());
            }

            // 存储原始提取JSON
            foodRecord.setScreenshotData(toJsonString(result));

            foodRecordRepository.save(foodRecord);
            logger.info("食物照片识别完成并回填 - foodRecordId: {}, 图片数量: {}, 识别食物数: {}",
                    foodRecord.getId(), imagesBase64.size(), foodItems != null ? foodItems.size() : 0);
        } catch (Exception e) {
            logger.error("食物照片异步识别失败 - foodRecordId: {}, 错误: {}", foodRecord.getId(), e.getMessage());
        }
    }

    private Double toDouble(Object value) {
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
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
            } else if (val instanceof List) {
                sb.append("[");
                List<?> list = (List<?>) val;
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    Object item = list.get(i);
                    if (item instanceof Map) {
                        sb.append(toJsonString((Map<String, Object>) item));
                    } else {
                        sb.append(String.valueOf(item));
                    }
                }
                sb.append("]");
            } else {
                sb.append(val);
            }
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}