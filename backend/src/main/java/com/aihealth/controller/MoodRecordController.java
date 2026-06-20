package com.aihealth.controller;

import com.aihealth.entity.MoodRecord;
import com.aihealth.entity.MoodPhoto;
import com.aihealth.entity.User;
import com.aihealth.service.MoodRecordService;
import com.aihealth.service.UserService;
import com.aihealth.util.ResponseBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/mood-records")
public class MoodRecordController {
    @Autowired
    private MoodRecordService moodRecordService;

    @Autowired
    private UserService userService;

    private final ResponseBuilder responseBuilder = new ResponseBuilder(new com.aihealth.util.PhotoConverter());

    // 创建情绪记录
    @PostMapping
    public Map<String, Object> addMoodRecord(@RequestParam("mood") String mood,
                                  @RequestParam("recordTime") String recordTime,
                                  @RequestParam("notes") String notes,
                                  @RequestParam("username") String username,
                                  @RequestParam(value = "photos", required = false) MultipartFile[] photos) {
        MoodRecord moodRecord = new MoodRecord();
        moodRecord.setMood(mood);
        // 解析时间格式，处理前端 datetime-local 格式（如 2023-10-01T12:00）
        try {
            // 尝试直接解析
            moodRecord.setRecordTime(java.time.LocalDateTime.parse(recordTime));
        } catch (Exception e) {
            // 如果解析失败，尝试添加秒数
            try {
                moodRecord.setRecordTime(java.time.LocalDateTime.parse(recordTime + ":00"));
            } catch (Exception ex) {
                ex.printStackTrace();
                // 如果仍然失败，使用当前时间
                moodRecord.setRecordTime(java.time.LocalDateTime.now());
            }
        }
        moodRecord.setNotes(notes);
        moodRecord.setUsername(username);
        
        // 根据username查询用户，获取userId
        User user = userService.getUserInfo(username);
        if (user != null) {
            moodRecord.setUserId(user.getId());
        } else {
            // 如果用户不存在，创建一个新用户
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword("123456"); // 默认密码
            newUser.setEmail(username + "@example.com"); // 默认邮箱
            try {
                newUser = userService.register(newUser);
                moodRecord.setUserId(newUser.getId());
            } catch (Exception e) {
                // 如果创建用户失败，设置默认值为0
                moodRecord.setUserId(0L);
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
                    // 存储所有图片到 MoodPhoto 表
                    List<MoodPhoto> moodPhotos = new ArrayList<>();
                    for (MultipartFile photo : photos) {
                        if (!photo.isEmpty()) {
                            // 创建 MoodPhoto 实体
                            MoodPhoto moodPhoto = new MoodPhoto();
                            moodPhoto.setMoodRecord(moodRecord);
                            moodPhoto.setPhotoData(photo.getBytes());
                            moodPhoto.setFilename(photo.getOriginalFilename());
                            moodPhoto.setContentType(photo.getContentType());
                            moodPhotos.add(moodPhoto);
                        }
                    }

                    // 设置图片列表
                    if (!moodPhotos.isEmpty()) {
                        moodRecord.setPhotos(moodPhotos);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        MoodRecord savedRecord = moodRecordService.addMoodRecord(moodRecord);
        return convertMoodRecord(savedRecord);
    }

    // 获取用户的情绪记录
    @GetMapping
    public List<Map<String, Object>> getMoodRecords(@RequestParam("username") String username,
                                          @RequestParam(value = "date", required = false) String date) {
        List<MoodRecord> records;
        if (date != null) {
            records = moodRecordService.getMoodRecordsByUsernameAndDate(username, date);
        } else {
            records = moodRecordService.getMoodRecordsByUsername(username);
        }
        
        // 转换记录，处理图片数据
        return records.stream().map(this::convertMoodRecord).collect(Collectors.toList());
    }

    // 转换 MoodRecord 对象为适合 JSON 序列化的 Map
    private Map<String, Object> convertMoodRecord(MoodRecord record) {
        Map<String, Object> result = responseBuilder.createBaseResponse();
        result.put("id", record.getId());
        result.put("username", record.getUsername());
        result.put("mood", record.getMood());
        result.put("recordTime", record.getRecordTime());
        result.put("notes", record.getNotes());
        result.put("favorited", record.isFavorited());

        // 使用工具类处理图片数据
        responseBuilder.addPhotosToResponse(result, record.getPhotos(), MoodPhoto::getPhotoData);

        return result;
    }

    // 更新情绪记录
    @PutMapping
    public Map<String, Object> updateMoodRecord(@RequestParam("id") Long id,
                                     @RequestParam("mood") String mood,
                                     @RequestParam("recordTime") String recordTime,
                                     @RequestParam("notes") String notes,
                                     @RequestParam("username") String username,
                                     @RequestParam(value = "photos", required = false) MultipartFile[] photos) {
        // 先获取原有记录，保留原有数据
        MoodRecord existingRecord = moodRecordService.getMoodRecordById(id);
        MoodRecord moodRecord = new MoodRecord();
        moodRecord.setId(id);
        moodRecord.setMood(mood);
        // 解析时间格式，处理前端 datetime-local 格式（如 2023-10-01T12:00）
        try {
            // 尝试直接解析
            moodRecord.setRecordTime(java.time.LocalDateTime.parse(recordTime));
        } catch (Exception e) {
            // 如果解析失败，尝试添加秒数
            try {
                moodRecord.setRecordTime(java.time.LocalDateTime.parse(recordTime + ":00"));
            } catch (Exception ex) {
                ex.printStackTrace();
                // 如果仍然失败，使用原有记录的时间
                moodRecord.setRecordTime(existingRecord.getRecordTime());
            }
        }
        moodRecord.setNotes(notes);
        moodRecord.setUsername(username);
        
        // 根据username查询用户，获取userId
        User user = userService.getUserInfo(username);
        if (user != null) {
            moodRecord.setUserId(user.getId());
        } else {
            // 如果用户不存在，设置默认值为0
            moodRecord.setUserId(0L);
        }
        
        moodRecord.setFavorited(existingRecord.isFavorited());
        
        // 处理图片数据
        try {
            // 处理所有上传的图片（包括新上传的和转换后的原有图片）
            List<MoodPhoto> moodPhotos = new ArrayList<>();
            
            // 处理上传的图片
            if (photos != null && photos.length > 0) {
                for (MultipartFile photo : photos) {
                    if (!photo.isEmpty()) {
                        // 创建 MoodPhoto 实体
                        MoodPhoto moodPhoto = new MoodPhoto();
                        moodPhoto.setMoodRecord(moodRecord);
                        moodPhoto.setPhotoData(photo.getBytes());
                        moodPhoto.setFilename(photo.getOriginalFilename());
                        moodPhoto.setContentType(photo.getContentType());
                        moodPhotos.add(moodPhoto);
                    }
                }
            }
            
            // 设置图片列表
            if (!moodPhotos.isEmpty()) {
                moodRecord.setPhotos(moodPhotos);
            } else {
                // 如果没有图片，设置空列表而不是null，避免Hibernate级联删除错误
                moodRecord.setPhotos(new ArrayList<>());
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 出错时保留原有图片
            moodRecord.setPhotos(existingRecord.getPhotos());
        }

        MoodRecord updatedRecord = moodRecordService.updateMoodRecord(moodRecord);
        return convertMoodRecord(updatedRecord);
    }

    // 删除情绪记录
    @DeleteMapping("/{id}")
    public void deleteMoodRecord(@PathVariable("id") Long id) {
        moodRecordService.deleteMoodRecord(id);
    }

    // 切换收藏状态
    @PostMapping("/{id}/favorite")
    public Map<String, Object> toggleFavorite(@PathVariable("id") Long id, @RequestBody FavoriteRequest request) {
        MoodRecord moodRecord = moodRecordService.getMoodRecordById(id);
        if (moodRecord != null) {
            moodRecord.setFavorited(request.isFavorited());
            MoodRecord updatedRecord = moodRecordService.saveMoodRecord(moodRecord);
            return convertMoodRecord(updatedRecord);
        }
        return null;
    }

    @DeleteMapping
    public void deleteAllMoodRecords() {
        moodRecordService.deleteAllMoodRecords();
    }

    @DeleteMapping("/batch-delete")
    public void batchDeleteMoodRecords(@RequestBody List<Long> ids) {
        moodRecordService.batchDeleteMoodRecords(ids);
    }

    // 内部类用于收藏状态请求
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

    // 获取情绪记录详情
    public MoodRecord getMoodRecordById(Long id) {
        return moodRecordService.getMoodRecordById(id);
    }
}
