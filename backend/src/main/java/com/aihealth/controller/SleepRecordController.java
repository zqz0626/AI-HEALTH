package com.aihealth.controller;

import com.aihealth.entity.SleepRecord;
import com.aihealth.entity.SleepPhoto;
import com.aihealth.service.SleepRecordService;
import com.aihealth.util.ResponseBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/sleep-records")
public class SleepRecordController {

    @Autowired
    private SleepRecordService sleepRecordService;

    private final ResponseBuilder responseBuilder = new ResponseBuilder(new com.aihealth.util.PhotoConverter());

    @GetMapping
    public List<Map<String, Object>> getSleepRecords(@RequestParam("username") String username, 
                                                @RequestParam(value = "year", required = false) Integer year,
                                                @RequestParam(value = "month", required = false) Integer month) {
        List<SleepRecord> records;
        if (year != null && month != null) {
            records = sleepRecordService.getSleepRecordsByUsernameAndMonth(username, year, month);
        } else {
            records = sleepRecordService.getSleepRecordsByUsername(username);
        }
        return records.stream().map(this::convertSleepRecord).collect(Collectors.toList());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> addSleepRecord(@RequestParam("recordName") String recordName,
                                           @RequestParam("sleepTime") String sleepTime,
                                           @RequestParam("wakeTime") String wakeTime,
                                           @RequestParam("duration") String duration,
                                           @RequestParam("sleepQuality") String sleepQuality,
                                           @RequestParam("notes") String notes,
                                           @RequestParam("username") String username,
                                           @RequestParam(value = "photos", required = false) MultipartFile[] photos,
                                           @RequestParam(value = "enableAi", defaultValue = "true") Boolean enableAi) {
        SleepRecord sleepRecord = new SleepRecord();
        sleepRecord.setRecordName(recordName);
        // 解析日期字符串为 LocalDateTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime sleepDateTime = LocalDateTime.parse(sleepTime, formatter);
        LocalDateTime wakeDateTime = LocalDateTime.parse(wakeTime, formatter);
        sleepRecord.setSleepTime(sleepDateTime);
        sleepRecord.setWakeTime(wakeDateTime);
        sleepRecord.setDuration(duration);
        sleepRecord.setSleepQuality(sleepQuality);
        sleepRecord.setNotes(notes);
        sleepRecord.setUsername(username);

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
                    // 存储所有图片到 SleepPhoto 表
                    List<SleepPhoto> sleepPhotos = new ArrayList<>();
                    for (MultipartFile photo : photos) {
                        if (!photo.isEmpty()) {
                            // 创建 SleepPhoto 实体
                            SleepPhoto sleepPhoto = new SleepPhoto();
                            sleepPhoto.setSleepRecord(sleepRecord);
                            sleepPhoto.setPhotoData(photo.getBytes());
                            sleepPhoto.setFilename(photo.getOriginalFilename());
                            sleepPhoto.setContentType(photo.getContentType());
                            sleepPhotos.add(sleepPhoto);
                        }
                    }

                    // 设置图片列表
                    if (!sleepPhotos.isEmpty()) {
                        sleepRecord.setPhotos(sleepPhotos);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        SleepRecord savedSleepRecord = sleepRecordService.addSleepRecord(sleepRecord, enableAi);
        return convertSleepRecord(savedSleepRecord);
    }

    @DeleteMapping("/{id}")
    public void deleteSleepRecord(@PathVariable("id") Long id) {
        sleepRecordService.deleteSleepRecord(id);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> updateSleepRecord(@PathVariable("id") Long id,
                                              @RequestParam("recordName") String recordName,
                                              @RequestParam("sleepTime") String sleepTime,
                                              @RequestParam("wakeTime") String wakeTime,
                                              @RequestParam("duration") String duration,
                                              @RequestParam("sleepQuality") String sleepQuality,
                                              @RequestParam("notes") String notes,
                                              @RequestParam(value = "username", required = false) String username,
                                              @RequestParam(value = "photos", required = false) MultipartFile[] photos,
                                              @RequestParam(value = "enableAi", defaultValue = "true") Boolean enableAi) {
        SleepRecord sleepRecord = sleepRecordService.getSleepRecordById(id);
        if (sleepRecord == null) {
            throw new RuntimeException("Sleep record not found");
        }

        sleepRecord.setRecordName(recordName);
        // 解析日期字符串为 LocalDateTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime sleepDateTime = LocalDateTime.parse(sleepTime, formatter);
        LocalDateTime wakeDateTime = LocalDateTime.parse(wakeTime, formatter);
        sleepRecord.setSleepTime(sleepDateTime);
        sleepRecord.setWakeTime(wakeDateTime);
        sleepRecord.setDuration(duration);
        sleepRecord.setSleepQuality(sleepQuality);
        sleepRecord.setNotes(notes);

        // 处理多张图片上传
        try {
            // 处理所有上传的图片
            List<SleepPhoto> sleepPhotos = new ArrayList<>();
            
            // 处理上传的图片
            if (photos != null && photos.length > 0) {
                for (MultipartFile photo : photos) {
                    if (!photo.isEmpty()) {
                        // 创建 SleepPhoto 实体
                        SleepPhoto sleepPhoto = new SleepPhoto();
                        sleepPhoto.setSleepRecord(sleepRecord);
                        sleepPhoto.setPhotoData(photo.getBytes());
                        sleepPhoto.setFilename(photo.getOriginalFilename());
                        sleepPhoto.setContentType(photo.getContentType());
                        sleepPhotos.add(sleepPhoto);
                    }
                }
            }
            
            // 设置图片列表
            if (!sleepPhotos.isEmpty()) {
                sleepRecord.setPhotos(sleepPhotos);
            } else {
                // 如果没有图片，设置空列表而不是null，避免Hibernate级联删除错误
                sleepRecord.setPhotos(new ArrayList<>());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        SleepRecord updatedSleepRecord = sleepRecordService.updateSleepRecord(sleepRecord, enableAi);
        return convertSleepRecord(updatedSleepRecord);
    }

    @DeleteMapping("/batch-delete")
    public void batchDeleteSleepRecords(@RequestBody List<Long> ids) {
        sleepRecordService.batchDeleteSleepRecords(ids);
    }

    @PostMapping("/{id}/favorite")
    public Map<String, Object> toggleFavorite(@PathVariable("id") Long id, @RequestBody FavoriteRequest request) {
        SleepRecord sleepRecord = sleepRecordService.getSleepRecordById(id);
        if (sleepRecord != null) {
            sleepRecord.setFavorited(request.isFavorited());
            SleepRecord updatedSleepRecord = sleepRecordService.updateSleepRecord(sleepRecord);
            return convertSleepRecord(updatedSleepRecord);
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

    // 转换 SleepRecord 对象为适合 JSON 序列化的 Map
    private Map<String, Object> convertSleepRecord(SleepRecord record) {
        Map<String, Object> result = responseBuilder.createBaseResponse();
        result.put("id", record.getId());
        result.put("username", record.getUsername());
        result.put("recordName", record.getRecordName());
        result.put("sleepTime", record.getSleepTime());
        result.put("wakeTime", record.getWakeTime());
        result.put("duration", record.getDuration());
        result.put("sleepQuality", record.getSleepQuality());
        result.put("notes", record.getNotes());
        result.put("favorited", record.isFavorited());

        // 使用工具类处理图片数据
        responseBuilder.addPhotosToResponse(result, record.getPhotos(), SleepPhoto::getPhotoData);

        return result;
    }
}
