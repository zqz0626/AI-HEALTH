/**
 * 用户服务接口
 * 定义用户相关的业务逻辑方法
 */
package com.aihealth.service;

import com.aihealth.entity.User;

public interface UserService {
    /**
     * 用户注册
     * @param user 用户实体
     * @return 注册后的用户实体
     */
    User register(User user);
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功的用户实体
     */
    User login(String username, String password);
    
    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return 用户实体
     */
    User getUserInfo(String username);
    
    /**
     * 根据用户ID获取用户信息
     * @param id 用户ID
     * @return 用户实体
     */
    User getUserInfoById(Long id);
    
    /**
     * 更新用户信息
     * @param user 用户实体
     * @return 更新后的用户实体
     */
    User updateUser(User user);
    
    /**
     * 修改密码
     * @param username 用户名
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(String username, String oldPassword, String newPassword);
    
    /**
     * 删除用户账户
     * @param username 用户名
     */
    void deleteAccount(String username);
    
    /**
     * 保存用户的过滤偏好
     * @param username 用户名
     * @param filterPreferences 过滤偏好
     */
    void saveFilterPreferences(String username, String filterPreferences);
    
    /**
     * 获取用户的过滤偏好
     * @param username 用户名
     * @return 过滤偏好
     */
    String getFilterPreferences(String username);

    /**
     * 保存AI助手设置
     * @param username 用户名
     * @param aiAssistantName AI助手名称
     * @param aiAssistantAvatarType AI助手头像类型
     * @param aiAssistantPersonality AI助手性格
     * @return 更新后的用户实体
     */
    User saveAiAssistantSettings(String username, String aiAssistantName, String aiAssistantAvatarType,
                                  String aiAssistantPersonality);

    /**
     * 保存AI助手头像
     * @param username 用户名
     * @param avatarData 头像数据
     * @param filename 文件名
     * @param contentType 内容类型
     * @return 更新后的用户实体
     */
    User saveAiAssistantAvatar(String username, byte[] avatarData, String filename, String contentType);

    /**
     * 获取AI助手设置
     * @param username 用户名
     * @return AI助手设置信息
     */
    java.util.Map<String, Object> getAiAssistantSettings(String username);
}