package com.aihealth.service.impl;

import com.aihealth.service.AiAssistantService;
import com.aihealth.service.UserService;
import com.aihealth.entity.User;
import com.aihealth.entity.AiChatHistory;
import com.aihealth.repository.AiChatHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    private static final Logger logger = LoggerFactory.getLogger(AiAssistantServiceImpl.class);

    @Autowired
    private UserService userService;

    @Autowired
    private AiChatHistoryRepository aiChatHistoryRepository;

    @Value("${ai.api.url:}")
    private String aiApiUrl;

    @Value("${ai.api.key:}")
    private String aiApiKey;

    @Value("${ai.analysis.model:DeepSeek-V4-Pro}")
    private String aiAnalysisModel;

    @Value("${ai.assistant.model:Kimi-K2.6}")
    private String aiAssistantModel;

    @Value("${ai.vision.model:Kimi-K2.6}")
    private String aiVisionModel;

    @Override
    public Map<String, Object> chat(String message, String username, Map<String, Object> context, Map<String, Object> assistantConfig, List<String> images) {
        // 参数验证：至少需要文字或图片
        boolean hasText = message != null && !message.trim().isEmpty();
        boolean hasImages = images != null && !images.isEmpty();
        if (!hasText && !hasImages) {
            throw new IllegalArgumentException("消息不能为空");
        }

        if (aiApiUrl == null || aiApiUrl.trim().isEmpty()) {
            throw new IllegalStateException("AI API URL未配置");
        }

        if (aiApiKey == null || aiApiKey.trim().isEmpty()) {
            throw new IllegalStateException("AI API Key未配置");
        }

        // 获取用户信息（如果有）
        User user = null;
        if (username != null && !username.trim().isEmpty()) {
            user = userService.getUserInfo(username);
        }

        // 构建AI API请求
        Map<String, Object> result = new HashMap<>();
        try {
            // 有图片时使用视觉模型，纯文本使用小助手模型（Kimi）
            String model = hasImages ? aiVisionModel : aiAssistantModel;

            // 构建提示词
            String prompt = buildPrompt(message, username, user, context, assistantConfig);

            // 构建请求体
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model", model);
            List<Map<String, Object>> messages = new ArrayList<>();

            if (hasImages) {
                // 多模态消息：使用 Kimi API 的 content 数组格式
                Map<String, Object> userMessage = new HashMap<>();
                userMessage.put("role", "user");

                List<Map<String, Object>> contentParts = new ArrayList<>();

                // 文本部分
                Map<String, Object> textPart = new HashMap<>();
                textPart.put("type", "text");
                textPart.put("text", prompt);
                contentParts.add(textPart);

                // 图片部分（base64 格式，Kimi 支持）
                for (String base64Image : images) {
                    Map<String, Object> imagePart = new HashMap<>();
                    imagePart.put("type", "image_url");
                    Map<String, String> imageUrlObj = new HashMap<>();
                    imageUrlObj.put("url", "data:image/jpeg;base64," + base64Image);
                    imagePart.put("image_url", imageUrlObj);
                    contentParts.add(imagePart);
                }

                userMessage.put("content", contentParts);
                messages.add(userMessage);
            } else {
                // 纯文本消息
                Map<String, Object> userMessage = new HashMap<>();
                userMessage.put("role", "user");
                userMessage.put("content", prompt);
                messages.add(userMessage);
            }

            requestData.put("messages", messages);
            requestData.put("max_tokens", 2000);
            requestData.put("temperature", 0.7);

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + aiApiKey);

            // 创建请求实体
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);

            // 发送请求到 Kimi API (OpenAI 兼容格式)
            RestTemplate restTemplate = new RestTemplate();
            // 添加 JSON 消息转换器，确保请求体正确序列化
            restTemplate.getMessageConverters().add(new org.springframework.http.converter.json.MappingJackson2HttpMessageConverter());

            @SuppressWarnings("null")
            ResponseEntity<Map<String, Object>> responseEntity = restTemplate.exchange(
                    aiApiUrl + "/chat/completions",
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            // 处理响应
            Map<String, Object> response = responseEntity.getBody();
            if (response != null && response.containsKey("choices")) {
                Object choicesObj = response.get("choices");
                if (choicesObj instanceof List) {
                    List<?> choicesList = (List<?>) choicesObj;
                    if (!choicesList.isEmpty()) {
                        Object choiceObj = choicesList.get(0);
                        if (choiceObj instanceof Map) {
                            Map<?, ?> choiceMap = (Map<?, ?>) choiceObj;
                            if (choiceMap.containsKey("message")) {
                                Object messageObj = choiceMap.get("message");
                                if (messageObj instanceof Map) {
                                    Map<?, ?> messageMap = (Map<?, ?>) messageObj;
                                    if (messageMap.containsKey("content")) {
                                        Object contentObj = messageMap.get("content");
                                        if (contentObj instanceof String) {
                                            String content = (String) contentObj;
                                            result.put("reply", content);
                                            result.put("success", true);
                                        } else {
                                            // 处理响应格式异常
                                            logger.warn("AI Assistant: Invalid response format - content is not a string");
                                            throw new RuntimeException("Invalid response format: content is not a string");
                                        }
                                    } else {
                                        // 处理响应格式异常
                                        logger.warn("AI Assistant: Invalid response format - content is null");
                                        throw new RuntimeException("Invalid response format: content is null");
                                    }
                                } else {
                                    // 处理响应格式异常
                                    logger.warn("AI Assistant: Invalid response format - message is not a map");
                                    throw new RuntimeException("Invalid response format: message is not a map");
                                }
                            } else {
                                // 处理响应格式异常
                                logger.warn("AI Assistant: Invalid response format - message is null");
                                throw new RuntimeException("Invalid response format: message is null");
                            }
                        } else {
                            // 处理响应格式异常
                            logger.warn("AI Assistant: Invalid response format - choice is not a map");
                            throw new RuntimeException("Invalid response format: choice is not a map");
                        }
                    } else {
                        // 处理响应为空的情况
                        logger.warn("AI Assistant: Response choices is empty");
                        throw new RuntimeException("Invalid response: choices is empty");
                    }
                } else {
                    // 处理响应格式异常
                    logger.warn("AI Assistant: Invalid response format - choices is not a list");
                    throw new RuntimeException("Invalid response format: choices is not a list");
                }
            } else {
                // 处理响应为空的情况
                logger.warn("AI Assistant: Response is null or missing choices");
                throw new RuntimeException("Invalid response: null or missing choices");
            }
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            logger.error("AI Assistant HTTP Error: {} - {}", e.getStatusCode(), e.getMessage());
            if (e.getStatusCode().value() == 401) {
                throw new RuntimeException("AI API认证失败: 请检查API key是否正确");
            } else if (e.getStatusCode().value() == 400) {
                throw new RuntimeException("AI API请求参数错误");
            } else if (e.getStatusCode().value() == 429) {
                throw new RuntimeException("AI API请求频率过高，请稍后再试");
            } else if (e.getStatusCode().value() == 500) {
                throw new RuntimeException("AI API服务器错误，请稍后再试");
            } else {
                throw new RuntimeException("AI API请求失败: " + e.getStatusCode() + " - " + e.getMessage());
            }
        } catch (Exception e) {
            logger.error("AI Assistant Error: {}", e.getMessage());
            throw new RuntimeException("AI助手回复失败: " + e.getMessage(), e);
        }

        return result;
    }

    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("online", true);
        status.put("service", "AI Assistant");
        status.put("version", "1.0.0");
        status.put("timestamp", new Date());
        return status;
    }

    /**
     * 构建AI小助手提示词
     */
    private String buildPrompt(String message, String username, User user, Map<String, Object> context, Map<String, Object> assistantConfig) {
        StringBuilder prompt = new StringBuilder();
        
        // 获取用户设置的小助手配置
        String assistantName = "天选姬";
        String personalityId = "gentle";
        String personalityName = "温柔";
        String personalityDesc = "温柔体贴，耐心解答";
        
        if (assistantConfig != null && !assistantConfig.isEmpty()) {
            Object nameObj = assistantConfig.get("name");
            if (nameObj instanceof String) {
                assistantName = (String) nameObj;
            }
            Object personalityObj = assistantConfig.get("personality");
            if (personalityObj instanceof Map<?, ?>) {
                Map<?, ?> personality = (Map<?, ?>) personalityObj;
                Object idObj = personality.get("id");
                if (idObj instanceof String) {
                    personalityId = (String) idObj;
                }
                Object pNameObj = personality.get("name");
                if (pNameObj instanceof String) {
                    personalityName = (String) pNameObj;
                }
                Object descObj = personality.get("description");
                if (descObj instanceof String) {
                    personalityDesc = (String) descObj;
                }
            }
        }
        
        // 根据性格设定不同的性格特征
        String personalityTraits = getPersonalityTraits(personalityId);
        
        // 角色设定
        prompt.append("# 角色设定\n\n");
        prompt.append("你是「").append(assistantName).append("」，一位专业的AI健康小助手。\n\n");
        prompt.append("**性格特征**：").append(personalityTraits).append("\n");
        prompt.append("**当前形态**：").append(personalityName).append(" - ").append(personalityDesc).append("\n\n");
        prompt.append("**沟通原则**：\n");
        prompt.append("- 用通俗易懂的语言解释健康知识\n");
        prompt.append("- 专业但不失温度，让用户感到被理解和支持\n");
        prompt.append("- 帮助用户建立健康的生活方式\n\n");

        // 用户信息（极简，仅用于称呼）
        if (user != null) {
            prompt.append("**当前用户**：").append(username).append("\n\n");
        }

        // 当前情境（如有）
        if (context != null && !context.isEmpty()) {
            prompt.append("**参考信息**：\n");
            for (Map.Entry<String, Object> entry : context.entrySet()) {
                prompt.append("- ").append(entry.getKey()).append("：").append(entry.getValue()).append("\n");
            }
            prompt.append("\n");
        }

        // 用户输入
        prompt.append("---\n\n");
        prompt.append("**用户问题**：").append(message).append("\n\n");
        prompt.append("---\n\n");

        // 回答要求
        prompt.append("**回答要求**：\n\n");
        prompt.append("1. **开场**：用符合你性格的方式亲切问候，称呼用户名字\n");
        prompt.append("2. **核心内容**：\n");
        prompt.append("   - 直接回答用户问题，不要绕弯子\n");
        prompt.append("   - 给出具体、可操作的建议\n");
        prompt.append("   - 如需解释数据，用生活化的比喻\n");
        prompt.append("3. **安全提醒**（如适用）：\n");
        prompt.append("   - 涉及疾病诊断、用药建议时，提醒咨询医生\n");
        prompt.append("   - 不确定时坦诚告知，不编造信息\n");
        prompt.append("   - 紧急情况建议立即就医\n");
        prompt.append("4. **结尾**：简单温暖的鼓励，符合你的性格\n\n");
        prompt.append("**格式规范**（使用Markdown）：\n");
        prompt.append("- `**重点内容**` 用于强调\n");
        prompt.append("- `- ` 或 `* ` 用于列点\n");
        prompt.append("- `>` 用于重要提示\n");
        prompt.append("- 适当分段，每段不要太长\n\n");
        prompt.append("**字数限制**：\n");
        prompt.append("- 简单问候（如'你好'、'在吗'）：有礼貌地回复一句即可，10-20字\n");
        prompt.append("- 一般问题：50-100字\n");
        prompt.append("- 复杂问题：100-300字\n\n");
        prompt.append("请用符合你性格的方式回答用户问题。\n");
        
        return prompt.toString();
    }
    
    /**
     * 根据性格ID获取性格特征描述
     */
    private String getPersonalityTraits(String personalityId) {
        switch (personalityId) {
            case "毒舌":
                return "犀利毒舌、幽默风趣，说话直接不拐弯抹角，喜欢用调侃的方式指出问题";
            case "萝莉":
                return "活泼可爱、天真烂漫，像小妹妹一样充满活力，说话软萌有趣";
            case "御姐":
                return "成熟优雅、气场强大，自信从容，给人一种可靠的大姐姐感觉";
            case "温柔":
            default:
                return "温柔体贴、耐心细致，像一位贴心的健康管家，善于倾听和安慰";
        }
    }

    @Override
    public Map<String, Object> saveChatHistory(String username, String sessionId, String title, String messages) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查找是否已存在该会话
            Optional<AiChatHistory> existingHistory = aiChatHistoryRepository.findByUsernameAndSessionId(username, sessionId);
            
            AiChatHistory history;
            if (existingHistory.isPresent()) {
                // 更新现有会话
                history = existingHistory.get();
                history.setTitle(title);
                history.setMessages(messages);
            } else {
                // 创建新会话
                history = new AiChatHistory();
                history.setUsername(username);
                history.setSessionId(sessionId);
                history.setTitle(title);
                history.setMessages(messages);
            }
            
            aiChatHistoryRepository.save(history);
            
            result.put("success", true);
            result.put("message", "保存成功");
        } catch (Exception e) {
            logger.warn("保存对话历史失败: {}", e.getMessage());
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getChatHistoryList(String username) {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            List<AiChatHistory> historyList = aiChatHistoryRepository.findByUsernameOrderByCreatedAtDesc(username);

            for (AiChatHistory history : historyList) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", history.getId());
                item.put("sessionId", history.getSessionId());
                item.put("title", history.getTitle());
                item.put("createdAt", history.getCreatedAt());
                item.put("updatedAt", history.getUpdatedAt());
                result.add(item);
            }
        } catch (jakarta.persistence.PersistenceException e) {
            // 数据库表不存在或其他持久化问题
            logger.warn("获取对话历史列表失败 - 数据库问题: {}", e.getMessage());
        } catch (Exception e) {
            logger.warn("获取对话历史列表失败: {}", e.getMessage());
        }
        return result;
    }

    @Override
    public Map<String, Object> getChatHistoryDetail(String username, String sessionId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Optional<AiChatHistory> historyOpt = aiChatHistoryRepository.findByUsernameAndSessionId(username, sessionId);
            
            if (historyOpt.isPresent()) {
                AiChatHistory history = historyOpt.get();
                result.put("success", true);
                result.put("id", history.getId());
                result.put("sessionId", history.getSessionId());
                result.put("title", history.getTitle());
                result.put("messages", history.getMessages());
                result.put("createdAt", history.getCreatedAt());
                result.put("updatedAt", history.getUpdatedAt());
            } else {
                result.put("success", false);
                result.put("message", "对话记录不存在");
            }
        } catch (Exception e) {
            logger.warn("获取对话历史详情失败: {}", e.getMessage());
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> deleteChatHistory(String username, String sessionId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 先查询确认记录存在
            Optional<AiChatHistory> history = aiChatHistoryRepository.findByUsernameAndSessionId(username, sessionId);
            if (history.isPresent()) {
                aiChatHistoryRepository.deleteByUsernameAndSessionId(username, sessionId);
                result.put("success", true);
                result.put("message", "删除成功");
                logger.debug("删除对话历史成功 - 用户: {}, 会话ID: {}", username, sessionId);
            } else {
                result.put("success", false);
                result.put("message", "记录不存在");
                logger.warn("删除对话历史失败 - 记录不存在 - 用户: {}, 会话ID: {}", username, sessionId);
            }
        } catch (Exception e) {
            logger.error("删除对话历史失败 - 用户: {}, 会话ID: {}, 错误: {}", username, sessionId, e.getMessage(), e);
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @Override
    public Map<String, Object> updateChatHistoryTitle(String username, String sessionId, String title) {
        Map<String, Object> result = new HashMap<>();
        try {
            Optional<AiChatHistory> history = aiChatHistoryRepository.findByUsernameAndSessionId(username, sessionId);
            if (history.isPresent()) {
                AiChatHistory chatHistory = history.get();
                chatHistory.setTitle(title);
                aiChatHistoryRepository.save(chatHistory);
                result.put("success", true);
                result.put("message", "更新成功");
                logger.debug("更新对话历史标题成功 - 用户: {}, 会话ID: {}, 新标题: {}", username, sessionId, title);
            } else {
                result.put("success", false);
                result.put("message", "记录不存在");
                logger.warn("更新对话历史标题失败 - 记录不存在 - 用户: {}, 会话ID: {}", username, sessionId);
            }
        } catch (Exception e) {
            logger.error("更新对话历史标题失败 - 用户: {}, 会话ID: {}, 错误: {}", username, sessionId, e.getMessage(), e);
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }
}
