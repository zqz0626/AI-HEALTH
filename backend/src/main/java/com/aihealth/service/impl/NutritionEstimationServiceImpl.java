package com.aihealth.service.impl;

import com.aihealth.service.NutritionEstimationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * 使用 AI 大模型根据食物名称和分量估算营养数据
 */
@Service
public class NutritionEstimationServiceImpl implements NutritionEstimationService {

    private static final Logger logger = LoggerFactory.getLogger(NutritionEstimationServiceImpl.class);

    private final RestTemplate restTemplate;

    @Value("${ai.api.url:}")
    private String aiApiUrl;

    @Value("${ai.api.key:}")
    private String aiApiKey;

    @Value("${ai.vision.model:Kimi-K2.6}")
    private String aiModel;

    public NutritionEstimationServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Map<String, Double> estimateNutrition(List<Map<String, Object>> foodItems) {
        Map<String, Double> result = new HashMap<>();
        result.put("totalCarbs", 0.0);
        result.put("totalProtein", 0.0);
        result.put("totalFat", 0.0);

        if (foodItems == null || foodItems.isEmpty()) {
            return result;
        }

        // 构建食物列表描述
        StringBuilder foodDesc = new StringBuilder();
        for (int i = 0; i < foodItems.size(); i++) {
            Map<String, Object> item = foodItems.get(i);
            String name = (String) item.getOrDefault("name", "未知食物");
            String amount = (String) item.getOrDefault("amount", "");
            foodDesc.append((i + 1)).append(". ").append(name);
            if (amount != null && !amount.isEmpty()) {
                foodDesc.append("（").append(amount).append("）");
            }
            foodDesc.append("\n");
        }

        try {
            String systemPrompt = "你是一个专业的营养分析师。根据食物名称和分量，估算碳水化合物、蛋白质和脂肪的克数。只返回JSON，不要任何解释。";

            String userPrompt = "请根据以下食物估算总营养成分（单位：克），返回JSON：\n\n" +
                    foodDesc.toString() + "\n" +
                    "返回格式：{\"totalCarbs\": 数字, \"totalProtein\": 数字, \"totalFat\": 数字}\n" +
                    "只返回JSON。";

            // 构建API请求
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model", aiModel);
            requestData.put("max_tokens", 300);
            requestData.put("temperature", 0.1);

            List<Map<String, Object>> messages = new ArrayList<>();

            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userPrompt);
            messages.add(userMsg);
            requestData.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + aiApiKey);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);

            logger.debug("发送营养估算请求 - 食物数: {}", foodItems.size());

            ResponseEntity<Map> responseEntity = restTemplate.exchange(
                    aiApiUrl + "/chat/completions",
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );

            Map<String, Object> response = responseEntity.getBody();
            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> msg = (Map<String, Object>) choice.get("message");
                    if (msg != null && msg.containsKey("content")) {
                        String jsonStr = ((String) msg.get("content")).trim();
                        // 清理 markdown 代码块标记
                        jsonStr = jsonStr.replaceAll("^```json\\s*", "")
                                         .replaceAll("^```\\s*", "")
                                         .replaceAll("\\s*```$", "")
                                         .trim();

                        Map<String, Double> parsed = parseNutritionJson(jsonStr);
                        if (parsed.get("totalCarbs") != 0.0 || parsed.get("totalProtein") != 0.0 || parsed.get("totalFat") != 0.0) {
                            result = parsed;
                            logger.info("营养估算完成 - 碳水:{}, 蛋白质:{}, 脂肪:{}",
                                    result.get("totalCarbs"), result.get("totalProtein"), result.get("totalFat"));
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("营养估算失败: {}", e.getMessage());
        }

        return result;
    }

    /**
     * 解析 AI 返回的营养 JSON
     */
    private Map<String, Double> parseNutritionJson(String jsonStr) {
        Map<String, Double> result = new HashMap<>();
        result.put("totalCarbs", 0.0);
        result.put("totalProtein", 0.0);
        result.put("totalFat", 0.0);

        try {
            String[] keys = {"totalCarbs", "totalProtein", "totalFat"};
            for (String key : keys) {
                int idx = jsonStr.indexOf("\"" + key + "\"");
                if (idx >= 0) {
                    int colon = jsonStr.indexOf(':', idx);
                    if (colon >= 0) {
                        // 跳过冒号后的空白
                        int valStart = colon + 1;
                        while (valStart < jsonStr.length() && Character.isWhitespace(jsonStr.charAt(valStart))) {
                            valStart++;
                        }
                        // 读取数字（包括小数点）
                        int valEnd = valStart;
                        while (valEnd < jsonStr.length() &&
                                (Character.isDigit(jsonStr.charAt(valEnd)) || jsonStr.charAt(valEnd) == '.')) {
                            valEnd++;
                        }
                        if (valEnd > valStart) {
                            try {
                                result.put(key, Double.parseDouble(jsonStr.substring(valStart, valEnd)));
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("解析营养JSON失败: {}", e.getMessage());
        }
        return result;
    }
}
