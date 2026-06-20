package com.aihealth.service.impl;

import com.aihealth.service.FoodImageRecognitionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Service
public class FoodImageRecognitionServiceImpl implements FoodImageRecognitionService {

    private static final Logger logger = LoggerFactory.getLogger(FoodImageRecognitionServiceImpl.class);

    private final RestTemplate restTemplate;

    @Value("${ai.api.url:}")
    private String aiApiUrl;

    @Value("${ai.api.key:}")
    private String aiApiKey;

    @Value("${ai.vision.model:Kimi-K2.6}")
    private String aiVisionModel;

    public FoodImageRecognitionServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Map<String, Object> recognizeFood(String imageBase64, String contentType) {
        Map<String, Object> result = new HashMap<>();
        result.put("foodItems", new ArrayList<Map<String, Object>>());
        result.put("extraNotes", "");
        result.put("totalCalories", null);
        result.put("totalCarbs", null);
        result.put("totalProtein", null);
        result.put("totalFat", null);

        if (imageBase64 == null || imageBase64.isEmpty()) {
            logger.warn("食物图片为空，跳过识别");
            return result;
        }

        try {
            String dataUri = "data:" + contentType + ";base64," + imageBase64;

            String instruction = "请识别这张食物照片中的所有食物，以JSON格式返回。\n" +
                    "**重要要求：必须返回卡路里估算值，即使不确定也要根据食物种类和分量给出合理估计。**\n" +
                    "对每种食物给出：\n" +
                    "- name: 食物名称（中文）\n" +
                    "- amount: 估算分量（如'约200g'、'一碗'、'半盘'）\n" +
                    "- calories: 估算卡路里（数字，必须提供，即使不确定也要估算）\n" +
                    "- carbs: 估算碳水化合物克数（数字）\n" +
                    "- protein: 估算蛋白质克数（数字）\n" +
                    "- fat: 估算脂肪克数（数字）\n" +
                    "同时对整餐给出总营养数据：totalCalories（总卡路里，必须提供）、totalCarbs（总碳水）、totalProtein（总蛋白质）、totalFat（总脂肪）。\n" +
                    "额外信息（如烹饪方式、是否油腻等）放入extraNotes。\n\n" +
                    "返回格式：{\"foodItems\": [{\"name\":\"...\", \"amount\":\"...\", \"calories\":数字, \"carbs\":数字, \"protein\":数字, \"fat\":数字}], " +
                    "\"totalCalories\": 数字, \"totalCarbs\": 数字, \"totalProtein\": 数字, \"totalFat\": 数字, \"extraNotes\": \"...\"}\n" +
                    "只返回JSON，不要解释。";

            // 构建多模态请求
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model", aiVisionModel);
            requestData.put("max_tokens", 800);
            requestData.put("temperature", 0.1);

            List<Map<String, Object>> messages = new ArrayList<>();

            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个食物营养分析器。只返回JSON，不要任何解释。");
            messages.add(systemMsg);

            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            List<Map<String, Object>> contentParts = new ArrayList<>();

            Map<String, Object> textPart = new HashMap<>();
            textPart.put("type", "text");
            textPart.put("text", instruction);
            contentParts.add(textPart);

            Map<String, Object> imagePart = new HashMap<>();
            imagePart.put("type", "image_url");
            Map<String, String> imageUrlObj = new HashMap<>();
            imageUrlObj.put("url", dataUri);
            imagePart.put("image_url", imageUrlObj);
            contentParts.add(imagePart);

            userMsg.put("content", contentParts);
            messages.add(userMsg);
            requestData.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + aiApiKey);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);

            logger.debug("发送食物识别请求 - 模型: {}", aiVisionModel);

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
                        jsonStr = jsonStr.replaceAll("^```json\\s*", "").replaceAll("^```\\s*", "").replaceAll("\\s*```$", "");

                        Map<String, Object> extracted = parseFoodJson(jsonStr);
                        result.put("foodItems", extracted.getOrDefault("foodItems", new ArrayList<>()));
                        result.put("totalCalories", extracted.getOrDefault("totalCalories", null));
                        result.put("totalCarbs", extracted.getOrDefault("totalCarbs", null));
                        result.put("totalProtein", extracted.getOrDefault("totalProtein", null));
                        result.put("totalFat", extracted.getOrDefault("totalFat", null));
                        result.put("extraNotes", extracted.getOrDefault("extraNotes", ""));
                        logger.info("食物识别完成 - 识别食物数: {}",
                                ((List<?>) result.get("foodItems")).size());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("食物识别失败: {}", e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> recognizeFoods(List<String> imagesBase64, List<String> contentTypes) {
        Map<String, Object> result = new HashMap<>();
        result.put("foodItems", new ArrayList<Map<String, Object>>());
        result.put("extraNotes", "");
        result.put("totalCalories", null);
        result.put("totalCarbs", null);
        result.put("totalProtein", null);
        result.put("totalFat", null);

        if (imagesBase64 == null || imagesBase64.isEmpty()) {
            logger.warn("食物图片为空，跳过识别");
            return result;
        }

        try {
            String instruction = "以下是多张食物照片，请综合分析这些图片中的所有食物，以JSON格式返回。\n" +
                    "**重要要求：必须返回卡路里估算值，即使不确定也要根据食物种类和分量给出合理估计。**\n" +
                    "对每种食物给出：\n" +
                    "- name: 食物名称（中文）\n" +
                    "- amount: 估算分量（如'约200g'、'一碗'、'半盘'）\n" +
                    "- calories: 估算卡路里（数字，必须提供，即使不确定也要估算）\n" +
                    "- carbs: 估算碳水化合物克数（数字）\n" +
                    "- protein: 估算蛋白质克数（数字）\n" +
                    "- fat: 估算脂肪克数（数字）\n" +
                    "同时对整餐给出总营养数据：totalCalories（总卡路里，必须提供）、totalCarbs（总碳水）、totalProtein（总蛋白质）、totalFat（总脂肪）。\n" +
                    "额外信息（如烹饪方式、是否油腻等）放入extraNotes。\n\n" +
                    "返回格式：{\"foodItems\": [{\"name\":\"...\", \"amount\":\"...\", \"calories\":数字, \"carbs\":数字, \"protein\":数字, \"fat\":数字}], " +
                    "\"totalCalories\": 数字, \"totalCarbs\": 数字, \"totalProtein\": 数字, \"totalFat\": 数字, \"extraNotes\": \"...\"}\n" +
                    "只返回JSON，不要解释。";

            // 构建多模态请求
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model", aiVisionModel);
            requestData.put("max_tokens", 1200);
            requestData.put("temperature", 0.1);

            List<Map<String, Object>> messages = new ArrayList<>();

            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个食物营养分析器。只返回JSON，不要任何解释。");
            messages.add(systemMsg);

            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            List<Map<String, Object>> contentParts = new ArrayList<>();

            Map<String, Object> textPart = new HashMap<>();
            textPart.put("type", "text");
            textPart.put("text", instruction);
            contentParts.add(textPart);

            // 添加所有图片
            for (int i = 0; i < imagesBase64.size(); i++) {
                String imageBase64 = imagesBase64.get(i);
                if (imageBase64 == null || imageBase64.isEmpty()) continue;

                String contentType = i < contentTypes.size() ? contentTypes.get(i) : "image/jpeg";
                String dataUri = "data:" + contentType + ";base64," + imageBase64;

                Map<String, Object> imagePart = new HashMap<>();
                imagePart.put("type", "image_url");
                Map<String, String> imageUrlObj = new HashMap<>();
                imageUrlObj.put("url", dataUri);
                imagePart.put("image_url", imageUrlObj);
                contentParts.add(imagePart);
            }

            userMsg.put("content", contentParts);
            messages.add(userMsg);
            requestData.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + aiApiKey);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);

            logger.debug("发送批量食物识别请求 - 图片数量: {}, 模型: {}", imagesBase64.size(), aiVisionModel);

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
                        jsonStr = jsonStr.replaceAll("^```json\\s*", "").replaceAll("^```\\s*", "").replaceAll("\\s*```$", "");

                        Map<String, Object> extracted = parseFoodJson(jsonStr);
                        result.put("foodItems", extracted.getOrDefault("foodItems", new ArrayList<>()));
                        result.put("totalCalories", extracted.getOrDefault("totalCalories", null));
                        result.put("totalCarbs", extracted.getOrDefault("totalCarbs", null));
                        result.put("totalProtein", extracted.getOrDefault("totalProtein", null));
                        result.put("totalFat", extracted.getOrDefault("totalFat", null));
                        result.put("extraNotes", extracted.getOrDefault("extraNotes", ""));
                        logger.info("批量食物识别完成 - 图片数量: {}, 识别食物数: {}",
                                imagesBase64.size(), ((List<?>) result.get("foodItems")).size());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("批量食物识别失败 - 图片数量: {}, 错误: {}", imagesBase64.size(), e.getMessage());
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseFoodJson(String jsonStr) {
        Map<String, Object> result = new HashMap<>();
        result.put("foodItems", new ArrayList<Map<String, Object>>());
        result.put("extraNotes", "");
        result.put("totalCalories", null);
        result.put("totalCarbs", null);
        result.put("totalProtein", null);
        result.put("totalFat", null);

        try {
            jsonStr = jsonStr.trim();
            int start = jsonStr.indexOf('{');
            int end = jsonStr.lastIndexOf('}');
            if (start >= 0 && end > start) {
                jsonStr = jsonStr.substring(start, end + 1);

                // 提取 totalCalories / totalCarbs / totalProtein / totalFat
                String[] topLevelNums = {"totalCalories", "totalCarbs", "totalProtein", "totalFat"};
                for (String key : topLevelNums) {
                    int tcIdx = jsonStr.indexOf("\"" + key + "\"");
                    if (tcIdx >= 0) {
                        int colon = jsonStr.indexOf(':', tcIdx);
                        if (colon >= 0) {
                            // 跳过冒号后的空格和可能的引号
                            int numStart = colon + 1;
                            while (numStart < jsonStr.length()) {
                                char c = jsonStr.charAt(numStart);
                                if (c == ' ' || c == '"') {
                                    numStart++;
                                } else {
                                    break;
                                }
                            }
                            // 提取数字（包括小数点）
                            int numEnd = numStart;
                            while (numEnd < jsonStr.length() &&
                                    (Character.isDigit(jsonStr.charAt(numEnd)) || jsonStr.charAt(numEnd) == '.')) {
                                numEnd++;
                            }
                            if (numEnd > numStart) {
                                try {
                                    result.put(key, Double.parseDouble(jsonStr.substring(numStart, numEnd)));
                                } catch (NumberFormatException ignored) {}
                            }
                        }
                    }
                }

                // 提取 extraNotes
                int enIdx = jsonStr.indexOf("\"extraNotes\"");
                if (enIdx >= 0) {
                    int colon = jsonStr.indexOf(':', enIdx);
                    if (colon >= 0) {
                        int qs = jsonStr.indexOf('"', colon);
                        if (qs >= 0) {
                            int qe = jsonStr.indexOf('"', qs + 1);
                            if (qe >= 0) {
                                result.put("extraNotes", jsonStr.substring(qs + 1, qe));
                            }
                        }
                    }
                }

                // 提取 foodItems 数组
                int fiIdx = jsonStr.indexOf("\"foodItems\"");
                if (fiIdx >= 0) {
                    int bracket = jsonStr.indexOf('[', fiIdx);
                    if (bracket >= 0) {
                        int closeBracket = findMatchingBracket(jsonStr, bracket);
                        if (closeBracket > bracket) {
                            String arrayStr = jsonStr.substring(bracket + 1, closeBracket).trim();
                            List<Map<String, Object>> items = new ArrayList<>();
                            // 分割对象
                            int depth = 0, objStart = -1;
                            for (int i = 0; i < arrayStr.length(); i++) {
                                char c = arrayStr.charAt(i);
                                if (c == '{') {
                                    if (depth == 0) objStart = i;
                                    depth++;
                                } else if (c == '}') {
                                    depth--;
                                    if (depth == 0 && objStart >= 0) {
                                        String objStr = arrayStr.substring(objStart, i + 1);
                                        Map<String, Object> item = parseFoodItem(objStr);
                                        if (!item.isEmpty()) items.add(item);
                                        objStart = -1;
                                    }
                                }
                            }
                            result.put("foodItems", items);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("解析食物JSON失败: {}", e.getMessage());
        }
        return result;
    }

    private Map<String, Object> parseFoodItem(String objStr) {
        Map<String, Object> item = new HashMap<>();
        String[] stringFields = {"name", "amount"};
        String[] numberFields = {"calories", "carbs", "protein", "fat"};
        // 解析字符串字段
        for (String field : stringFields) {
            int idx = objStr.indexOf("\"" + field + "\"");
            if (idx >= 0) {
                int colon = objStr.indexOf(':', idx);
                if (colon >= 0) {
                    String valStr = objStr.substring(colon + 1).trim();
                    int endIdx = valStr.indexOf(',');
                    if (endIdx < 0) endIdx = valStr.indexOf('}');
                    if (endIdx >= 0) valStr = valStr.substring(0, endIdx);
                    valStr = valStr.trim().replaceAll("^\"|\"$", "");
                    item.put(field, valStr);
                }
            }
        }
        // 解析数字字段
        for (String field : numberFields) {
            int idx = objStr.indexOf("\"" + field + "\"");
            if (idx >= 0) {
                int colon = objStr.indexOf(':', idx);
                if (colon >= 0) {
                    String valStr = objStr.substring(colon + 1).trim();
                    int endIdx = valStr.indexOf(',');
                    if (endIdx < 0) endIdx = valStr.indexOf('}');
                    if (endIdx >= 0) valStr = valStr.substring(0, endIdx);
                    valStr = valStr.trim().replaceAll("^\"|\"$", "");
                    try {
                        item.put(field, Double.parseDouble(valStr));
                    } catch (NumberFormatException e) {
                        item.put(field, valStr);
                    }
                }
            }
        }
        return item;
    }

    private int findMatchingBracket(String s, int openIdx) {
        int depth = 0;
        for (int i = openIdx; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }
}
