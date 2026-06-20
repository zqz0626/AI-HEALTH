package com.aihealth.service;

import java.util.List;
import java.util.Map;

public interface AiAssistantService {

    /**
     * 处理用户聊天请求（支持图片）
     * @param message 用户消息文本
     * @param username 用户名
     * @param context 上下文信息
     * @param assistantConfig 小助手配置信息（名称、性格等）
     * @param images Base64 编码的图片列表（不含 data URI 前缀）
     * @return AI回复和更新后的上下文
     */
    Map<String, Object> chat(String message, String username, Map<String, Object> context, Map<String, Object> assistantConfig, List<String> images);

    /**
     * 获取AI小助手状态
     * @return 状态信息
     */
    Map<String, Object> getStatus();

    /**
     * 保存对话历史
     * @param username 用户名
     * @param sessionId 会话ID
     * @param title 对话标题
     * @param messages 消息列表（JSON字符串）
     * @return 保存结果
     */
    Map<String, Object> saveChatHistory(String username, String sessionId, String title, String messages);

    /**
     * 获取用户的对话历史列表
     * @param username 用户名
     * @return 对话历史列表
     */
    List<Map<String, Object>> getChatHistoryList(String username);

    /**
     * 获取指定对话的详细内容
     * @param username 用户名
     * @param sessionId 会话ID
     * @return 对话内容
     */
    Map<String, Object> getChatHistoryDetail(String username, String sessionId);

    /**
     * 删除对话历史
     * @param username 用户名
     * @param sessionId 会话ID
     * @return 删除结果
     */
    Map<String, Object> deleteChatHistory(String username, String sessionId);

    /**
     * 更新对话历史标题
     * @param username 用户名
     * @param sessionId 会话ID
     * @param title 新标题
     * @return 更新结果
     */
    Map<String, Object> updateChatHistoryTitle(String username, String sessionId, String title);
}
