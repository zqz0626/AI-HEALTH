package com.aihealth.controller;

import com.aihealth.entity.WeightRecord;
import com.aihealth.entity.User;
import com.aihealth.service.WeightRecordService;
import com.aihealth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/weight-records")
public class WeightRecordController {
    
    private final WeightRecordService weightRecordService;
    
    @Autowired
    private UserService userService;
    
    public WeightRecordController(WeightRecordService weightRecordService) {
        this.weightRecordService = weightRecordService;
    }
    
    @PostMapping
    public Map<String, Object> addWeightRecord(@RequestParam("weight") String weight,
                                    @RequestParam("recordDate") String recordDate,
                                    @RequestParam("notes") String notes,
                                    @RequestParam("username") String username) {
        try {
            WeightRecord weightRecord = new WeightRecord();
            weightRecord.setWeight(Double.parseDouble(weight));
            // 解析日期时间格式，处理前端 datetime-local 控件格式（如 2023-10-01T12:00）
            try {
                weightRecord.setRecordDate(java.time.LocalDateTime.parse(recordDate));
            } catch (Exception e) {
                e.printStackTrace();
                // 如果解析失败，使用当前日期时间
                weightRecord.setRecordDate(java.time.LocalDateTime.now());
            }
            weightRecord.setNotes(notes);
            weightRecord.setUsername(username);

            // 根据username查询用户，获取userId
            User user = userService.getUserInfo(username);
            if (user != null) {
                weightRecord.setUserId(user.getId());
            } else {
                // 如果用户不存在，创建一个新用户
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setPassword("123456"); // 默认密码
                newUser.setEmail(username + "@example.com"); // 默认邮箱
                try {
                    newUser = userService.register(newUser);
                    weightRecord.setUserId(newUser.getId());
                } catch (Exception e) {
                    // 如果创建用户失败，设置默认值为0
                    weightRecord.setUserId(0L);
                }
            }

            WeightRecord savedRecord = weightRecordService.saveWeightRecord(weightRecord);
            return convertWeightRecord(savedRecord);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return error;
        }
    }
    
    @GetMapping
    public List<Map<String, Object>> getWeightRecords(@RequestParam("username") String username) {
        try {
            List<WeightRecord> records = weightRecordService.getWeightRecordsByUsername(username);
            // 转换记录
            return records.stream().map(this::convertWeightRecord).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // 转换 WeightRecord 对象为适合 JSON 序列化的 Map
    private Map<String, Object> convertWeightRecord(WeightRecord record) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", record.getId());
        result.put("username", record.getUsername());
        result.put("weight", record.getWeight());
        result.put("recordDate", record.getRecordDate());
        result.put("notes", record.getNotes());
        result.put("favorited", record.isFavorited());
        
        return result;
    }
    
    @DeleteMapping("/{id}")
    public void deleteWeightRecord(@PathVariable("id") Long id) {
        weightRecordService.deleteWeightRecord(id);
    }
    
    @PutMapping
    public Map<String, Object> updateWeightRecord(@RequestParam("id") Long id,
                                     @RequestParam("weight") String weight,
                                     @RequestParam("recordDate") String recordDate,
                                     @RequestParam("notes") String notes,
                                     @RequestParam("username") String username) {
        // 先获取原有记录，保留原有数据
        WeightRecord existingRecord = weightRecordService.getWeightRecordById(id);
        WeightRecord weightRecord = new WeightRecord();
        weightRecord.setId(id);
        weightRecord.setWeight(Double.parseDouble(weight));
        // 解析日期时间格式，处理前端 datetime-local 控件格式（如 2023-10-01T12:00）
            try {
                weightRecord.setRecordDate(java.time.LocalDateTime.parse(recordDate));
            } catch (Exception e) {
                e.printStackTrace();
                // 如果解析失败，使用原有记录的日期时间
                weightRecord.setRecordDate(existingRecord.getRecordDate());
            }
        weightRecord.setNotes(notes);
        weightRecord.setUsername(username);
        
        // 根据username查询用户，获取userId
        User user = userService.getUserInfo(username);
        if (user != null) {
            weightRecord.setUserId(user.getId());
        } else {
            // 如果用户不存在，设置默认值为0
            weightRecord.setUserId(0L);
        }
        
        weightRecord.setFavorited(existingRecord.isFavorited());

        WeightRecord updatedRecord = weightRecordService.saveWeightRecord(weightRecord);
        return convertWeightRecord(updatedRecord);
    }
    
    @DeleteMapping("/batch-delete")
    public void batchDeleteWeightRecords(@RequestBody List<Long> ids) {
        weightRecordService.batchDeleteWeightRecords(ids);
    }
    
    @PostMapping("/{id}/favorite")
    public Map<String, Object> toggleFavorite(@PathVariable("id") Long id, @RequestBody FavoriteRequest request) {
        WeightRecord weightRecord = weightRecordService.getWeightRecordById(id);
        if (weightRecord != null) {
            weightRecord.setFavorited(request.isFavorited());
            WeightRecord updatedRecord = weightRecordService.saveWeightRecord(weightRecord);
            return convertWeightRecord(updatedRecord);
        }
        return null;
    }
    
    // 请求体类
    public static class BatchDeleteRequest {
        private List<Long> ids;
        
        public List<Long> getIds() {
            return ids;
        }
        
        public void setIds(List<Long> ids) {
            this.ids = ids;
        }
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
}