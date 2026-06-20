package com.aihealth.service.impl;

import com.aihealth.entity.User;
import com.aihealth.entity.UserAvatar;
import com.aihealth.entity.AiAssistantAvatar;
import com.aihealth.repository.UserRepository;
import com.aihealth.repository.FoodRecordRepository;
import com.aihealth.repository.WeightRecordRepository;
import com.aihealth.repository.MoodRecordRepository;
import com.aihealth.repository.SleepRecordRepository;
import com.aihealth.repository.WorkoutRepository;
import com.aihealth.repository.UserPhotoRepository;
import com.aihealth.repository.AiChatHistoryRepository;
import com.aihealth.repository.AiAssistantAvatarRepository;
import com.aihealth.repository.HealthAnalysisRecordRepository;
import com.aihealth.repository.NotificationRepository;
import com.aihealth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.hibernate.Hibernate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.HashMap;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodRecordRepository foodRecordRepository;

    @Autowired
    private WeightRecordRepository weightRecordRepository;

    @Autowired
    private MoodRecordRepository moodRecordRepository;

    @Autowired
    private SleepRecordRepository sleepRecordRepository;

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private UserPhotoRepository userPhotoRepository;

    @Autowired
    private AiChatHistoryRepository aiChatHistoryRepository;

    @Autowired
    private AiAssistantAvatarRepository aiAssistantAvatarRepository;

    @Autowired
    private HealthAnalysisRecordRepository healthAnalysisRecordRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public User register(User user) {
        logger.info("开始用户注册，用户名: {}", user.getUsername());
        try {
            // 检查用户名是否已存在
            if (userRepository.findByUsername(user.getUsername()) != null) {
                logger.warn("用户名已存在: {}", user.getUsername());
                throw new RuntimeException("用户名已存在");
            }
            
            // 验证密码长度不小于6位
            if (user.getPassword().length() < 6) {
                logger.warn("密码长度不足，用户名: {}", user.getUsername());
                throw new RuntimeException("密码长度不能小于6位");
            }

            // 验证密码格式，只能包含字母、数字、@和_
            if (!user.getPassword().matches("^[a-zA-Z0-9@_]+$")) {
                logger.warn("密码格式错误，用户名: {}", user.getUsername());
                throw new RuntimeException("密码只能包含字母、数字、@和_");
            }

            // 设置注册日期
            if (user.getRegistrationDate() == null) {
                user.setRegistrationDate(java.time.LocalDate.now().toString());
                logger.debug("设置注册日期: {}", user.getRegistrationDate());
            }

            // 对密码进行哈希处理
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            User savedUser = userRepository.save(user);
            logger.info("用户注册成功，ID: {}", savedUser.getId());
            return savedUser;
        } catch (RuntimeException e) {
            logger.error("用户注册失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public User login(String username, String password) {
        logger.info("用户登录尝试，用户名: {}", username);
        try {
            User user = userRepository.findByUsername(username);
            if (user == null) {
                logger.warn("用户不存在: {}", username);
                throw new RuntimeException("用户名和密码不匹配");
            }
            if (!passwordEncoder.matches(password, user.getPassword())) {
                logger.warn("密码错误，用户名: {}", username);
                throw new RuntimeException("用户名和密码不匹配");
            }
            logger.info("用户登录成功，ID: {}", user.getId());
            return user;
        } catch (RuntimeException e) {
            logger.error("用户登录失败: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public User getUserInfo(String username) {
        User user = userRepository.findByUsername(username);
        if (user != null) {
            // 在事务内初始化懒加载关联，避免 LazyInitializationException
            Hibernate.initialize(user.getPhotos());
            Hibernate.initialize(user.getAvatar());
        }
        return user;
    }

    @Override
    public User getUserInfoById(Long id) {
        if (id == null) {
            return null;
        }
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            Hibernate.initialize(user.getPhotos());
            Hibernate.initialize(user.getAvatar());
        }
        return user;
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        Long userId = user.getId();
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        User existingUser = userRepository.findById(userId).orElse(null);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查用户名是否已被其他用户使用
        if (user.getUsername() != null && !existingUser.getUsername().equals(user.getUsername())) {
            User existingByUsername = userRepository.findByUsername(user.getUsername());
            if (existingByUsername != null) {
                throw new RuntimeException("用户名已存在");
            }
            existingUser.setUsername(user.getUsername());
        }
        
        // 更新用户信息，只更新非空字段
        if (user.getEmail() != null) {
            existingUser.setEmail(user.getEmail());
        }
        if (user.getAvatar() != null) {
            // 如果用户已有头像，更新现有头像的属性
            if (existingUser.getAvatar() != null) {
                UserAvatar existingAvatar = existingUser.getAvatar();
                existingAvatar.setPhotoData(user.getAvatar().getPhotoData());
                existingAvatar.setFilename(user.getAvatar().getFilename());
                existingAvatar.setContentType(user.getAvatar().getContentType());
                // 不需要设置 user，因为已经关联
            } else {
                // 否则设置新头像
                user.getAvatar().setUser(existingUser);
                existingUser.setAvatar(user.getAvatar());
            }
        }
        
        if (user.getPhotos() != null) {
            // 更新用户的个性图片
            existingUser.setPhotos(user.getPhotos());
        }
        

        if (user.getTitle() != null) {
            existingUser.setTitle(user.getTitle());
        }
        if (user.getGender() != null) {
            existingUser.setGender(user.getGender());
        }
        if (user.getHeight() != null) {
            existingUser.setHeight(user.getHeight());
        }
        if (user.getWeight() != null) {
            existingUser.setWeight(user.getWeight());
        }
        if (user.getBodyFatPercentage() != null) {
            existingUser.setBodyFatPercentage(user.getBodyFatPercentage());
        }
        if (user.getLifestyle() != null) {
            existingUser.setLifestyle(user.getLifestyle());
        }
        if (user.getCity() != null) {
            existingUser.setCity(user.getCity());
        }
        if (user.getBirthDate() != null) {
            existingUser.setBirthDate(user.getBirthDate());
        }
        if (user.getBio() != null) {
            existingUser.setBio(user.getBio());
        }
        if (user.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(user.getPhoneNumber());
        }
        if (user.getQq() != null) {
            existingUser.setQq(user.getQq());
        }
        if (user.getGoal() != null) {
            existingUser.setGoal(user.getGoal());
        }
        if (user.getAnalysisNotes() != null) {
            existingUser.setAnalysisNotes(user.getAnalysisNotes());
        }
        // 不更新注册日期，保持原有值
        // 只有当传入的密码是明文（不是BCrypt加密格式）时才更新密码
        if (user.getPassword() != null && !user.getPassword().isEmpty() && !isEncryptedPassword(user.getPassword())) {
            // 验证密码长度不小于6位
            if (user.getPassword().length() < 6) {
                throw new RuntimeException("密码长度不能小于6位");
            }

            // 验证密码格式，只能包含字母、数字、@和_
            if (!user.getPassword().matches("^[a-zA-Z0-9@_]+$")) {
                throw new RuntimeException("密码只能包含字母、数字、@和_");
            }
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        // 根据用户名查找用户
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        
        // 验证新密码不能和旧密码相同
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new RuntimeException("新密码不能和旧密码相同");
        }

        // 验证密码长度不小于6位
        if (newPassword.length() < 6) {
            throw new RuntimeException("密码长度不能小于6位");
        }

        // 验证密码格式，只能包含字母、数字、@和_
        if (!newPassword.matches("^[a-zA-Z0-9@_]+$")) {
            throw new RuntimeException("密码只能包含字母、数字、@和_");
        }
        
        // 加密新密码并更新
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * 检查密码是否已经是BCrypt加密格式
     * BCrypt加密后的密码格式为：$2a$10$... 或 $2b$10$... 等
     */
    private boolean isEncryptedPassword(String password) {
        return password != null && password.startsWith("$2");
    }

    @Override
    @Transactional
    public void deleteAccount(String username) {
        // 根据用户名查找用户
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 删除用户相关的所有记录和数据
        // 1. 删除食物记录
        foodRecordRepository.deleteByUsername(username);

        // 2. 删除体重记录
        weightRecordRepository.deleteByUsername(username);

        // 3. 删除情绪记录
        moodRecordRepository.deleteByUsername(username);

        // 4. 删除睡眠记录
        sleepRecordRepository.deleteByUsername(username);

        // 5. 删除运动记录
        workoutRepository.deleteByUsername(username);

        // 6. 删除用户照片
        userPhotoRepository.deleteByUser(user);

        // 7. 删除AI助手对话历史
        aiChatHistoryRepository.deleteByUsername(username);

        // 8. 删除AI助手头像
        AiAssistantAvatar aiAvatar = user.getAiAssistantAvatar();
        if (aiAvatar != null) {
            aiAssistantAvatarRepository.delete(aiAvatar);
        }

        // 9. 删除健康分析报告（包括已收藏的报告）
        healthAnalysisRecordRepository.deleteByUsername(username);

        // 10. 删除消息通知
        notificationRepository.deleteAllByUsername(username);

        // 11. 最后删除用户
        userRepository.delete(user);
    }

    @Override
    @Transactional
    public void saveFilterPreferences(String username, String filterPreferences) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return;
        }
        user.setFilterPreferences(filterPreferences);
        userRepository.save(user);
    }

    @Override
    public String getFilterPreferences(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return "";
        }
        return user.getFilterPreferences() != null ? user.getFilterPreferences() : "";
    }

    @Override
    @Transactional
    public User saveAiAssistantSettings(String username, String aiAssistantName, String aiAssistantAvatarType,
                                        String aiAssistantPersonality) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setAiAssistantName(aiAssistantName);
        user.setAiAssistantAvatarType(aiAssistantAvatarType);
        user.setAiAssistantPersonality(aiAssistantPersonality);

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User saveAiAssistantAvatar(String username, byte[] avatarData, String filename, String contentType) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 处理头像数据
        if (avatarData != null && avatarData.length > 0) {
            AiAssistantAvatar avatar = user.getAiAssistantAvatar();
            if (avatar == null) {
                // 创建新头像
                avatar = new AiAssistantAvatar();
                avatar.setUser(user);
                user.setAiAssistantAvatar(avatar);
            }
            avatar.setPhotoData(avatarData);
            avatar.setFilename(filename);
            avatar.setContentType(contentType);
        }

        return userRepository.save(user);
    }

    @Override
    public Map<String, Object> getAiAssistantSettings(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return new HashMap<>();
        }

        Map<String, Object> settings = new HashMap<>();
        settings.put("name", user.getAiAssistantName() != null ? user.getAiAssistantName() : "AI小助手");
        settings.put("avatarType", user.getAiAssistantAvatarType() != null ? user.getAiAssistantAvatarType() : "icon");
        settings.put("personality", user.getAiAssistantPersonality() != null ? user.getAiAssistantPersonality() : "gentle");

        // 处理头像数据
        AiAssistantAvatar avatar = user.getAiAssistantAvatar();
        if (avatar != null && avatar.getPhotoData() != null) {
            String base64Avatar = java.util.Base64.getEncoder().encodeToString(avatar.getPhotoData());
            settings.put("avatarData", base64Avatar);
            settings.put("avatarContentType", avatar.getContentType());
        }

        return settings;
    }
}