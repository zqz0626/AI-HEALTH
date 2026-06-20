package com.aihealth.controller;

import com.aihealth.service.AiAssistantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/ai-assistant")
public class AiAssistantController {

    private static final Logger logger = LoggerFactory.getLogger(AiAssistantController.class);

    @Autowired
    private AiAssistantService aiAssistantService;
    
    /**
     * 处理AI小助手聊天请求
     * @param request 包含用户消息和上下文的请求
     * @return AI的回复
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> request) {
        String message = request.get("message") != null ? (String) request.get("message") : "";
        String username = request.get("username") != null ? (String) request.get("username") : null;
        Map<String, Object> context = request.get("context") instanceof Map ? (Map<String, Object>) request.get("context") : new HashMap<>();
        Map<String, Object> assistantConfig = request.get("assistantConfig") instanceof Map ? (Map<String, Object>) request.get("assistantConfig") : new HashMap<>();
        List<String> images = request.get("images") instanceof List ? (List<String>) request.get("images") : new ArrayList<>();
        
        Map<String, Object> response = aiAssistantService.chat(message, username, context, assistantConfig, images);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取AI小助手的状态
     * @return AI小助手的状态信息
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = aiAssistantService.getStatus();
        return ResponseEntity.ok(status);
    }
    
    /**
     * 保存对话历史
     * @param request 包含对话信息的请求
     * @return 保存结果
     */
    @PostMapping("/history")
    public ResponseEntity<Map<String, Object>> saveChatHistory(@RequestBody Map<String, Object> request) {
        String username = request.get("username") != null ? (String) request.get("username") : null;
        String sessionId = request.get("sessionId") != null ? (String) request.get("sessionId") : null;
        String title = request.get("title") != null ? (String) request.get("title") : "新对话";
        String messages = request.get("messages") != null ? (String) request.get("messages") : null;
        
        if (username == null || sessionId == null || messages == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "参数不完整");
            return ResponseEntity.badRequest().body(error);
        }
        
        Map<String, Object> response = aiAssistantService.saveChatHistory(username, sessionId, title, messages);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取用户的对话历史列表
     * @param username 用户名
     * @return 对话历史列表
     */
    @GetMapping("/history/{username}")
    public ResponseEntity<?> getChatHistoryList(@PathVariable("username") String username) {
        logger.debug("获取对话历史列表 - 用户名: {}", username);

        // 参数校验
        if (username == null || username.trim().isEmpty() || "null".equals(username) || "undefined".equals(username)) {
            logger.warn("获取对话历史列表失败 - 用户名无效: {}", username);
            return ResponseEntity.ok(new ArrayList<>());
        }

        try {
            List<Map<String, Object>> historyList = aiAssistantService.getChatHistoryList(username);
            logger.debug("获取对话历史列表成功 - 用户: {}, 记录数: {}", username, historyList.size());
            return ResponseEntity.ok(historyList);
        } catch (Exception e) {
            logger.error("获取对话历史列表异常 - 用户: {}, 错误: {}", username, e.getMessage());
            // 返回空列表而不是错误，让前端正常处理
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    
    /**
     * 获取指定对话的详细内容
     * @param username 用户名
     * @param sessionId 会话ID
     * @return 对话内容
     */
    @GetMapping("/history/{username}/{sessionId}")
    public ResponseEntity<Map<String, Object>> getChatHistoryDetail(
            @PathVariable("username") String username,
            @PathVariable("sessionId") String sessionId) {
        Map<String, Object> detail = aiAssistantService.getChatHistoryDetail(username, sessionId);
        return ResponseEntity.ok(detail);
    }
    
    /**
     * 删除对话历史
     * @param username 用户名
     * @param sessionId 会话ID
     * @return 删除结果
     */
    @DeleteMapping("/history/{username}/{sessionId}")
    public ResponseEntity<Map<String, Object>> deleteChatHistory(
            @PathVariable("username") String username,
            @PathVariable("sessionId") String sessionId) {
        Map<String, Object> response = aiAssistantService.deleteChatHistory(username, sessionId);
        return ResponseEntity.ok(response);
    }

    /**
     * 更新对话历史标题
     * @param username 用户名
     * @param sessionId 会话ID
     * @param request 包含新标题的请求
     * @return 更新结果
     */
    @PutMapping("/history/{username}/{sessionId}/title")
    public ResponseEntity<Map<String, Object>> updateChatHistoryTitle(
            @PathVariable("username") String username,
            @PathVariable("sessionId") String sessionId,
            @RequestBody Map<String, String> request) {
        String title = request.get("title");
        Map<String, Object> response = aiAssistantService.updateChatHistoryTitle(username, sessionId, title);
        return ResponseEntity.ok(response);
    }
}
