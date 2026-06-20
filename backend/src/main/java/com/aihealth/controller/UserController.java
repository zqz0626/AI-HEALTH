/**
 * 用户控制器
 * 负责处理用户相关的请求，包括注册、登录、获取用户信息、更新用户信息等
 */
package com.aihealth.controller;

import com.aihealth.entity.User;
import com.aihealth.entity.UserAvatar;
import com.aihealth.entity.UserPhoto;
import com.aihealth.service.UserService;
import com.aihealth.repository.UserRepository;
import com.aihealth.dto.UserRegisterRequest;
import com.aihealth.dto.UserLoginRequest;
import com.aihealth.dto.UserResponse;
import com.aihealth.dto.ChangePasswordRequest;
import com.aihealth.dto.SecurityQuestionRequest;
import com.aihealth.config.JwtUtil;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.io.IOException;


@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody UserRegisterRequest request, HttpServletRequest httpRequest) {
        // 使用 Token 机制验证验证码
        if (!CaptchaController.validateCaptchaByToken(request.getCaptchaToken(), request.getCaptcha())) {
            throw new RuntimeException("验证码错误");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        User registeredUser = userService.register(user);
        
        UserResponse response = new UserResponse();
        response.setId(registeredUser.getId());
        response.setUsername(registeredUser.getUsername());
        response.setEmail(registeredUser.getEmail());
        response.setTitle(registeredUser.getTitle());
        response.setGender(registeredUser.getGender());
        response.setHeight(registeredUser.getHeight());
        response.setWeight(registeredUser.getWeight());
        response.setBodyFatPercentage(registeredUser.getBodyFatPercentage());
        response.setLifestyle(registeredUser.getLifestyle());
        response.setCity(registeredUser.getCity());
        response.setBirthDate(registeredUser.getBirthDate());
        response.setBio(registeredUser.getBio());
        response.setPhoneNumber(registeredUser.getPhoneNumber());
        response.setQq(registeredUser.getQq());
        response.setGoal(registeredUser.getGoal());
        response.setAnalysisNotes(registeredUser.getAnalysisNotes());
        response.setRegistrationDate(registeredUser.getRegistrationDate());
        response.setFilterPreferences(registeredUser.getFilterPreferences());
        response.setPhotos(new ArrayList<>());
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(registeredUser.getUsername());
        response.setToken(token);
        
        return response;
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody UserLoginRequest request, HttpServletRequest httpRequest) {
        // 使用 Token 机制验证验证码
        if (!CaptchaController.validateCaptchaByToken(request.getCaptchaToken(), request.getCaptcha())) {
            throw new RuntimeException("验证码错误");
        }
        User loggedInUser = userService.login(request.getUsername(), request.getPassword());
        
        UserResponse response = new UserResponse();
        response.setId(loggedInUser.getId());
        response.setUsername(loggedInUser.getUsername());
        response.setEmail(loggedInUser.getEmail());
        response.setTitle(loggedInUser.getTitle());
        response.setGender(loggedInUser.getGender());
        response.setHeight(loggedInUser.getHeight());
        response.setWeight(loggedInUser.getWeight());
        response.setBodyFatPercentage(loggedInUser.getBodyFatPercentage());
        response.setLifestyle(loggedInUser.getLifestyle());
        response.setCity(loggedInUser.getCity());
        response.setBirthDate(loggedInUser.getBirthDate());
        response.setBio(loggedInUser.getBio());
        response.setPhoneNumber(loggedInUser.getPhoneNumber());
        response.setQq(loggedInUser.getQq());
        response.setGoal(loggedInUser.getGoal());
        response.setAnalysisNotes(loggedInUser.getAnalysisNotes());
        response.setRegistrationDate(loggedInUser.getRegistrationDate());
        response.setFilterPreferences(loggedInUser.getFilterPreferences());
        response.setPhotos(new ArrayList<>());
        
        // 处理头像信息
        if (loggedInUser.getAvatar() != null) {
            UserResponse.AvatarResponse avatarInfo = new UserResponse.AvatarResponse();
            avatarInfo.setId(loggedInUser.getAvatar().getId());
            avatarInfo.setPhotoData(java.util.Base64.getEncoder().encodeToString(loggedInUser.getAvatar().getPhotoData()));
            avatarInfo.setFilename(loggedInUser.getAvatar().getFilename());
            avatarInfo.setContentType(loggedInUser.getAvatar().getContentType());
            response.setAvatar(avatarInfo);
        }
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(loggedInUser.getUsername());
        response.setToken(token);
        
        return response;
    }

    @GetMapping("/info")
    public UserResponse getUserInfo(@RequestParam("username") String username) {
        // 根据用户名查询用户信息
        User user = userService.getUserInfo(username);
        UserResponse response = new UserResponse();
        if (user != null) {
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setTitle(user.getTitle());
            response.setGender(user.getGender());
            response.setHeight(user.getHeight());
            response.setWeight(user.getWeight());
            response.setBodyFatPercentage(user.getBodyFatPercentage());
            response.setLifestyle(user.getLifestyle());
            response.setCity(user.getCity());
            response.setBirthDate(user.getBirthDate());
            response.setBio(user.getBio());
            response.setPhoneNumber(user.getPhoneNumber());
            response.setQq(user.getQq());
            response.setGoal(user.getGoal());
            response.setAnalysisNotes(user.getAnalysisNotes());
            response.setRegistrationDate(user.getRegistrationDate());
            response.setFilterPreferences(user.getFilterPreferences());
            
            // 处理头像信息
            if (user.getAvatar() != null) {
                UserResponse.AvatarResponse avatarInfo = new UserResponse.AvatarResponse();
                avatarInfo.setId(user.getAvatar().getId());
                avatarInfo.setPhotoData(java.util.Base64.getEncoder().encodeToString(user.getAvatar().getPhotoData()));
                avatarInfo.setFilename(user.getAvatar().getFilename());
                avatarInfo.setContentType(user.getAvatar().getContentType());
                response.setAvatar(avatarInfo);
            }
            
            // 处理个性图片
            if (user.getPhotos() != null && !user.getPhotos().isEmpty()) {
                List<String> photos = new ArrayList<>();
                for (UserPhoto photo : user.getPhotos()) {
                    if (photo.getPhotoData() != null) {
                        // 将 byte[] 转换为 Base64 字符串，并添加 data:image/jpeg;base64, 前缀
                        String base64Photo = java.util.Base64.getEncoder().encodeToString(photo.getPhotoData());
                        String photoUrl = "data:image/jpeg;base64," + base64Photo;
                        photos.add(photoUrl);
                    }
                }
                response.setPhotos(photos);
            } else {
                response.setPhotos(new ArrayList<>());
            }
        } else {
            // 用户不存在，返回空的响应
            response.setPhotos(new ArrayList<>());
        }
        
        return response;
    }

    @PutMapping("/update")
    public UserResponse updateUserInfo(
                              @RequestParam("id") Long id,
                              @RequestParam("username") String username,
                              @RequestParam("email") String email,
                              @RequestParam("title") String title,
                              @RequestParam("gender") String gender,
                              @RequestParam(value = "height", required = false) String heightStr,
                              @RequestParam(value = "weight", required = false) String weightStr,
                              @RequestParam(value = "bodyFatPercentage", required = false) String bodyFatPercentageStr,
                              @RequestParam("lifestyle") String lifestyle,
                              @RequestParam("city") String city,
                              @RequestParam("birthDate") String birthDate,
                              @RequestParam("bio") String bio,
                              @RequestParam("phoneNumber") String phoneNumber,
                              @RequestParam("qq") String qq,
                              @RequestParam("goal") String goal,
                              @RequestParam("analysisNotes") String analysisNotes) {
        
        logger.debug("收到更新用户信息请求，ID: {}", id);
        logger.debug("用户名: {}", username);
        logger.debug("邮箱: {}", email);
        logger.debug("标题: {}", title);
        logger.debug("性别: {}", gender);
        logger.debug("身高: {}", heightStr);
        logger.debug("体重: {}", weightStr);
        logger.debug("体脂率: {}", bodyFatPercentageStr);
        logger.debug("生活习惯: {}", lifestyle);
        logger.debug("城市: {}", city);
        logger.debug("出生日期: {}", birthDate);
        logger.debug("个人简介: {}", bio);
        logger.debug("电话号码: {}", phoneNumber);
        logger.debug("QQ: {}", qq);
        logger.debug("目标: {}", goal);
        logger.debug("分析备注: {}", analysisNotes);
        
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(email);
        user.setTitle(title);
        user.setGender(gender);
        
        // 处理身高和体重的空值
        if (heightStr != null && !heightStr.equals("null") && !heightStr.isEmpty()) {
            user.setHeight(Double.parseDouble(heightStr));
        }
        
        if (weightStr != null && !weightStr.equals("null") && !weightStr.isEmpty()) {
            user.setWeight(Double.parseDouble(weightStr));
        }
        
        // 处理体脂率的空值
        if (bodyFatPercentageStr != null && !bodyFatPercentageStr.equals("null") && !bodyFatPercentageStr.isEmpty()) {
            user.setBodyFatPercentage(Double.parseDouble(bodyFatPercentageStr));
        }
        
        user.setLifestyle(lifestyle);
        user.setCity(city);
        user.setBirthDate(birthDate);
        user.setBio(bio);
        user.setPhoneNumber(phoneNumber);
        user.setQq(qq);
        user.setGoal(goal);
        user.setAnalysisNotes(analysisNotes);
        
        User updatedUser = userService.updateUser(user);
        
        UserResponse response = new UserResponse();
        response.setId(updatedUser.getId());
        response.setUsername(updatedUser.getUsername());
        response.setEmail(updatedUser.getEmail());
        response.setTitle(updatedUser.getTitle());
        response.setGender(updatedUser.getGender());
        response.setHeight(updatedUser.getHeight());
        response.setWeight(updatedUser.getWeight());
        response.setBodyFatPercentage(updatedUser.getBodyFatPercentage());
        response.setLifestyle(updatedUser.getLifestyle());
        response.setCity(updatedUser.getCity());
        response.setBirthDate(updatedUser.getBirthDate());
        response.setBio(updatedUser.getBio());
        response.setPhoneNumber(updatedUser.getPhoneNumber());
        response.setQq(updatedUser.getQq());
        response.setGoal(updatedUser.getGoal());
        response.setAnalysisNotes(updatedUser.getAnalysisNotes());
        response.setRegistrationDate(updatedUser.getRegistrationDate());
        response.setFilterPreferences(updatedUser.getFilterPreferences());
        
        // 处理头像信息
        if (updatedUser.getAvatar() != null) {
            UserResponse.AvatarResponse avatarInfo = new UserResponse.AvatarResponse();
            avatarInfo.setId(updatedUser.getAvatar().getId());
            avatarInfo.setPhotoData(java.util.Base64.getEncoder().encodeToString(updatedUser.getAvatar().getPhotoData()));
            avatarInfo.setFilename(updatedUser.getAvatar().getFilename());
            avatarInfo.setContentType(updatedUser.getAvatar().getContentType());
            response.setAvatar(avatarInfo);
        }
        
        return response;
    }
    
    @PostMapping("/update-avatar")
    public UserResponse updateAvatar(@RequestParam("id") String idStr,
                           @RequestParam("avatar") MultipartFile avatar) {
        
        // 转换id为Long类型
        Long id = null;
        try {
            id = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            throw new RuntimeException("无效的用户ID");
        }
        
        // 先获取现有用户信息
        User existingUser = userService.getUserInfoById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (avatar != null && !avatar.isEmpty()) {
            try {
                byte[] avatarBytes = avatar.getBytes();
                String filename = avatar.getOriginalFilename();
                String contentType = avatar.getContentType();
                
                // 直接更新现有用户的头像
                if (existingUser.getAvatar() != null) {
                    // 更新现有头像
                    existingUser.getAvatar().setPhotoData(avatarBytes);
                    existingUser.getAvatar().setFilename(filename);
                    existingUser.getAvatar().setContentType(contentType);
                } else {
                    // 创建新头像
                    UserAvatar userAvatar = new UserAvatar();
                    userAvatar.setPhotoData(avatarBytes);
                    userAvatar.setFilename(filename);
                    userAvatar.setContentType(contentType);
                    userAvatar.setUser(existingUser);
                    existingUser.setAvatar(userAvatar);
                }
                
                // 保存更新后的用户
                existingUser = userService.updateUser(existingUser);
            } catch (IOException e) {
                throw new RuntimeException("Failed to process avatar file", e);
            }
        }
        
        UserResponse response = new UserResponse();
        response.setId(existingUser.getId());
        response.setUsername(existingUser.getUsername());
        response.setEmail(existingUser.getEmail());
        response.setTitle(existingUser.getTitle());
        response.setGender(existingUser.getGender());
        response.setHeight(existingUser.getHeight());
        response.setWeight(existingUser.getWeight());
        response.setBodyFatPercentage(existingUser.getBodyFatPercentage());
        response.setLifestyle(existingUser.getLifestyle());
        response.setCity(existingUser.getCity());
        response.setBirthDate(existingUser.getBirthDate());
        response.setBio(existingUser.getBio());
        response.setPhoneNumber(existingUser.getPhoneNumber());
        response.setQq(existingUser.getQq());
        response.setGoal(existingUser.getGoal());
        response.setAnalysisNotes(existingUser.getAnalysisNotes());
        response.setRegistrationDate(existingUser.getRegistrationDate());
        response.setFilterPreferences(existingUser.getFilterPreferences());
        
        // 处理头像信息
        if (existingUser.getAvatar() != null) {
            UserResponse.AvatarResponse avatarInfo = new UserResponse.AvatarResponse();
            avatarInfo.setId(existingUser.getAvatar().getId());
            avatarInfo.setPhotoData(java.util.Base64.getEncoder().encodeToString(existingUser.getAvatar().getPhotoData()));
            avatarInfo.setFilename(existingUser.getAvatar().getFilename());
            avatarInfo.setContentType(existingUser.getAvatar().getContentType());
            response.setAvatar(avatarInfo);
        }
        
        return response;
    }

    @PostMapping("/change-password")
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request.getUsername(), request.getOldPassword(), request.getNewPassword());
    }

    @DeleteMapping("/delete")
    public void deleteAccount(@RequestParam("username") String username) {
        userService.deleteAccount(username);
    }

    // 忘记密码 - 获取密保问题
    @GetMapping("/security-question")
    public Map<String, Object> getSecurityQuestion(@RequestParam("username") String username) {
        logger.debug("Received username: {}", username);
        // 修剪用户名，去除前后空格
        if (username != null) {
            username = username.trim();
            logger.debug("Trimmed username: {}", username);
        }

        User user = userService.getUserInfo(username);
        logger.debug("Found user: {}", user);
        if (user == null) {
            logger.warn("User not found for username: {}", username);
            throw new RuntimeException("用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        if (user.getSecurityQuestion() != null && !user.getSecurityQuestion().isEmpty()) {
            logger.debug("Security question found: {}", user.getSecurityQuestion());
            result.put("hasSecurityQuestion", true);
            result.put("securityQuestion", user.getSecurityQuestion());
        } else {
            logger.debug("No security question found for user: {}", username);
            result.put("hasSecurityQuestion", false);
            result.put("message", "该用户未设置密保问题");
        }
        return result;
    }

    // 忘记密码 - 验证密保答案并重置密码
    @PostMapping("/reset-password")
    public void resetPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String securityAnswer = request.get("securityAnswer");
        String newPassword = request.get("newPassword");
        
        // 修剪用户名，去除前后空格
        if (username != null) {
            username = username.trim();
        }
        
        if (username == null || username.isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        
        User user = userService.getUserInfo(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证密保答案
        if (user.getSecurityAnswer() == null || user.getSecurityAnswer().isEmpty()) {
            throw new RuntimeException("该用户未设置密保问题");
        }
        
        if (!securityAnswer.equals(user.getSecurityAnswer())) {
            throw new RuntimeException("密保答案错误");
        }
        
        // 验证密码长度不小于6位
        if (newPassword.length() < 6) {
            throw new RuntimeException("密码长度不能小于6位");
        }

        // 验证密码格式，只能包含字母、数字、@和_
        if (!newPassword.matches("^[a-zA-Z0-9@_]+$")) {
            throw new RuntimeException("密码只能包含字母、数字、@和_");
        }

        // 重置密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // 设置密保问题和答案
    @PostMapping("/set-security-question")
    public void setSecurityQuestion(@Valid @RequestBody SecurityQuestionRequest request) {
        User user = userService.getUserInfo(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        user.setSecurityQuestion(request.getSecurityQuestion());
        user.setSecurityAnswer(request.getSecurityAnswer());
        userRepository.save(user);
    }

    private boolean validateCaptcha(String inputCaptcha, HttpSession session) {
        if (inputCaptcha == null || inputCaptcha.isEmpty()) {
            return false;
        }
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null) {
            return false;
        }
        return inputCaptcha.toLowerCase().equals(sessionCaptcha);
    }

    @PostMapping("/filter-preferences")
    public void saveFilterPreferences(@RequestParam(value = "username", required = false) String username, @RequestParam("filterPreferences") String filterPreferences) {
        if (username != null && !username.trim().isEmpty()) {
            userService.saveFilterPreferences(username, filterPreferences);
        }
    }

    @GetMapping("/filter-preferences")
    public String getFilterPreferences(@RequestParam(value = "username", required = false) String username) {
        if (username != null && !username.trim().isEmpty()) {
            return userService.getFilterPreferences(username);
        }
        return null;
    }

    /**
     * 保存AI助手设置
     */
    @PostMapping("/ai-assistant-settings")
    public Map<String, Object> saveAiAssistantSettings(@RequestBody Map<String, Object> request) {
        String username = request.get("username") != null ? (String) request.get("username") : null;
        String name = request.get("name") != null ? (String) request.get("name") : "AI小助手";
        String avatarType = request.get("avatarType") != null ? (String) request.get("avatarType") : "icon";
        String personality = request.get("personality") != null ? (String) request.get("personality") : "gentle";

        if (username == null || username.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "用户名不能为空");
            return error;
        }

        User user = userService.saveAiAssistantSettings(username, name, avatarType, personality);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        result.put("name", user.getAiAssistantName());
        result.put("avatarType", user.getAiAssistantAvatarType());
        result.put("personality", user.getAiAssistantPersonality());
        return result;
    }

    /**
     * 上传AI助手头像
     */
    @PostMapping(value = "/ai-assistant-avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> uploadAiAssistantAvatar(@RequestParam("username") String username,
                                                        @RequestParam("avatar") MultipartFile avatar) {
        Map<String, Object> result = new HashMap<>();

        if (username == null || username.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "用户名不能为空");
            return result;
        }

        if (avatar == null || avatar.isEmpty()) {
            result.put("success", false);
            result.put("message", "头像文件不能为空");
            return result;
        }

        try {
            byte[] avatarData = avatar.getBytes();
            String filename = avatar.getOriginalFilename();
            String contentType = avatar.getContentType();

            User user = userService.saveAiAssistantAvatar(username, avatarData, filename, contentType);

            // 返回头像数据
            if (user.getAiAssistantAvatar() != null && user.getAiAssistantAvatar().getPhotoData() != null) {
                String base64Avatar = java.util.Base64.getEncoder().encodeToString(user.getAiAssistantAvatar().getPhotoData());
                result.put("avatarData", base64Avatar);
                result.put("avatarContentType", user.getAiAssistantAvatar().getContentType());
            }

            result.put("success", true);
            result.put("message", "头像上传成功");
        } catch (Exception e) {
            logger.error("上传AI助手头像失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", "头像上传失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取AI助手设置
     */
    @GetMapping("/ai-assistant-settings")
    public Map<String, Object> getAiAssistantSettings(@RequestParam(value = "username", required = false) String username) {
        if (username == null || username.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "用户名不能为空");
            return error;
        }

        return userService.getAiAssistantSettings(username);
    }

    @PostMapping(value = "/update-photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse updatePhotos(@RequestParam("id") String idStr,
                                           @RequestParam(value = "photos", required = false) MultipartFile[] photos) {
        
        // 转换id为Long类型
        Long id = null;
        try {
            id = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            throw new RuntimeException("无效的用户ID");
        }
        
        // 先获取现有用户信息
        User existingUser = userService.getUserInfoById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        try {
            // 清空现有图片列表（实现删除功能）
            List<UserPhoto> existingPhotos = existingUser.getPhotos();
            if (existingPhotos != null) {
                existingPhotos.clear();
            } else {
                existingPhotos = new ArrayList<>();
            }
            
            // 处理上传的图片
            if (photos != null && photos.length > 0) {
                for (MultipartFile photo : photos) {
                    if (!photo.isEmpty()) {
                        // 创建 UserPhoto 实体
                        UserPhoto userPhoto = new UserPhoto();
                        userPhoto.setUser(existingUser);
                        userPhoto.setPhotoData(photo.getBytes());
                        userPhoto.setFilename(photo.getOriginalFilename());
                        userPhoto.setContentType(photo.getContentType());
                        existingPhotos.add(userPhoto);
                    }
                }
            }
            
            // 设置图片列表
            existingUser.setPhotos(existingPhotos);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to process photos", e);
        }

        // 保存更新后的用户
        existingUser = userService.updateUser(existingUser);
        
        UserResponse response = new UserResponse();
        response.setId(existingUser.getId());
        response.setUsername(existingUser.getUsername());
        
        // 处理个性图片
        if (existingUser.getPhotos() != null && !existingUser.getPhotos().isEmpty()) {
            List<String> photosList = new ArrayList<>();
            for (UserPhoto photo : existingUser.getPhotos()) {
                if (photo.getPhotoData() != null) {
                    // 将 byte[] 转换为 Base64 字符串，并添加 data:image/jpeg;base64, 前缀
                    String base64Photo = java.util.Base64.getEncoder().encodeToString(photo.getPhotoData());
                    String photoUrl = "data:image/jpeg;base64," + base64Photo;
                    photosList.add(photoUrl);
                }
            }
            response.setPhotos(photosList);
        } else {
            response.setPhotos(new ArrayList<>());
        }
        
        return response;
    }
}