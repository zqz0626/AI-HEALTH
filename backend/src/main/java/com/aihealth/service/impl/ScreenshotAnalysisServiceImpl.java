package com.aihealth.service.impl;

import com.aihealth.service.ScreenshotAnalysisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Service
public class ScreenshotAnalysisServiceImpl implements ScreenshotAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(ScreenshotAnalysisServiceImpl.class);

    private final RestTemplate restTemplate;

    @Value("${ai.api.url:}")
    private String aiApiUrl;

    @Value("${ai.api.key:}")
    private String aiApiKey;

    @Value("${ai.vision.model:Kimi-K2.6}")
    private String aiVisionModel;

    public ScreenshotAnalysisServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Map<String, Object> analyzeScreenshot(String imageBase64, String contentType, String sceneType) {
        Map<String, Object> result = new HashMap<>();
        result.put("structuredData", new HashMap<String, Object>());
        result.put("extraNotes", "");

        if (imageBase64 == null || imageBase64.isEmpty()) {
            logger.warn("截图数据为空，跳过识别");
            return result;
        }

        try {
            String dataUri = "data:" + contentType + ";base64," + imageBase64;

            // 构建识别指令
            String instruction = buildExtractionPrompt(sceneType);

            // 构建多模态请求体（OpenAI vision format）
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model", aiVisionModel);

            List<Map<String, Object>> messages = new ArrayList<>();

            // system message
            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个数据提取器。只返回JSON，不要任何解释或额外文字。");
            messages.add(systemMsg);

            // user message with image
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
            requestData.put("max_tokens", 800);
            requestData.put("temperature", 0.1);

            // 构建请求
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + aiApiKey);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);

            logger.debug("发送截图识别请求 - 场景: {}, 模型: {}", sceneType, aiVisionModel);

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
                        // 清理可能的markdown包裹
                        jsonStr = jsonStr.replaceAll("^```json\\s*", "").replaceAll("^```\\s*", "").replaceAll("\\s*```$", "");

                        // 解析JSON
                        Map<String, Object> extracted = parseExtractedJson(jsonStr, sceneType);
                        result.put("structuredData", extracted.getOrDefault("structuredData", new HashMap<>()));
                        result.put("extraNotes", extracted.getOrDefault("extraNotes", ""));
                        logger.info("截图识别完成 - 场景: {}, 提取字段数: {}", sceneType,
                                ((Map<?, ?>) result.get("structuredData")).size());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("截图识别失败 - 场景: {}, 错误: {}", sceneType, e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> analyzeScreenshots(List<String> imagesBase64, List<String> contentTypes, String sceneType) {
        Map<String, Object> result = new HashMap<>();
        result.put("structuredData", new HashMap<String, Object>());
        result.put("extraNotes", "");

        if (imagesBase64 == null || imagesBase64.isEmpty()) {
            logger.warn("截图数据为空，跳过识别");
            return result;
        }

        try {
            // 构建识别指令
            String instruction = buildExtractionPrompt(sceneType);
            if ("workout".equals(sceneType)) {
                instruction = "以下是多张运动App截图，请综合分析这些图片并提取信息。\n" + instruction;
            } else if ("sleep".equals(sceneType)) {
                instruction = "以下是多张睡眠App截图，请综合分析这些图片并提取信息。\n" + instruction;
            }

            // 构建多模态请求体（OpenAI vision format）
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model", aiVisionModel);

            List<Map<String, Object>> messages = new ArrayList<>();

            // system message
            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一个数据提取器。只返回JSON，不要任何解释或额外文字。");
            messages.add(systemMsg);

            // user message with multiple images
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
            requestData.put("max_tokens", 1200);
            requestData.put("temperature", 0.1);

            // 构建请求
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + aiApiKey);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);

            logger.debug("发送批量截图识别请求 - 场景: {}, 图片数量: {}, 模型: {}", sceneType, imagesBase64.size(), aiVisionModel);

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
                        // 清理可能的markdown包裹
                        jsonStr = jsonStr.replaceAll("^```json\\s*", "").replaceAll("^```\\s*", "").replaceAll("\\s*```$", "");

                        // 解析JSON
                        Map<String, Object> extracted = parseExtractedJson(jsonStr, sceneType);
                        result.put("structuredData", extracted.getOrDefault("structuredData", new HashMap<>()));
                        result.put("extraNotes", extracted.getOrDefault("extraNotes", ""));
                        logger.info("批量截图识别完成 - 场景: {}, 图片数量: {}, 提取字段数: {}", 
                                sceneType, imagesBase64.size(),
                                ((Map<?, ?>) result.get("structuredData")).size());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("批量截图识别失败 - 场景: {}, 图片数量: {}, 错误: {}", sceneType, imagesBase64.size(), e.getMessage());
        }

        return result;
    }

    /**
     * 构建提取指令
     */
    private String buildExtractionPrompt(String sceneType) {
        if ("workout".equals(sceneType)) {
            return "请从这张运动App截图中提取以下信息，以JSON格式返回。\n" +
                    "可以提取到的数值字段放入structuredData：\n" +
                    "- duration: 运动时长（分钟，数字）\n" +
                    "- distance: 运动距离（公里，数字）\n" +
                    "- calories: 消耗卡路里（数字）\n" +
                    "- avgHeartRate: 平均心率（数字）\n" +
                    "- pace: 平均配速（字符串，如\"5分30秒/公里\"）\n" +
                    "- cadence: 步频（数字，步/分钟）\n" +
                    "- exerciseType: 运动类型（中文字符串，如\"跑步\"/\"骑行\"/\"游泳\"）\n\n" +
                    "无法匹配上述字段的任何其他信息（如海拔、训练效果、区段时间等）全部放入extraNotes（一个字符串）。\n\n" +
                    "返回格式：{\"structuredData\": {...}, \"extraNotes\": \"...\"}";
        } else if ("sleep".equals(sceneType)) {
            return "请从这张睡眠App截图中提取以下信息，以JSON格式返回。\n" +
                    "可以提取到的数值字段放入structuredData：\n" +
                    "- duration: 总睡眠时长（分钟，数字）\n" +
                    "- deepSleepMinutes: 深睡时长（分钟，数字）\n" +
                    "- remMinutes: REM时长（分钟，数字）\n" +
                    "- lightSleepMinutes: 浅睡时长（分钟，数字）\n" +
                    "- sleepScore: 睡眠评分（数字，0-100）\n" +
                    "- awakeCount: 醒来次数（数字）\n" +
                    "- sleepQuality: 睡眠质量描述（字符串，如\"良好\"/\"一般\"/\"较差\"）\n\n" +
                    "无法匹配上述字段的任何其他信息（如心率变异性、呼吸频率、体温等）全部放入extraNotes（一个字符串）。\n\n" +
                    "返回格式：{\"structuredData\": {...}, \"extraNotes\": \"...\"}";
        }
        return "请从这张截图中提取所有可见的结构化数据，以JSON格式返回。";
    }

    /**
     * 解析提取的JSON
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseExtractedJson(String jsonStr, String sceneType) {
        Map<String, Object> result = new HashMap<>();
        result.put("structuredData", new HashMap<String, Object>());
        result.put("extraNotes", "");

        try {
            // 简单解析（避免引入Jackson依赖，使用手动解析作为兜底）
            jsonStr = jsonStr.trim();
            if (!jsonStr.startsWith("{")) {
                // 尝试提取第一个JSON块
                int start = jsonStr.indexOf('{');
                int end = jsonStr.lastIndexOf('}');
                if (start >= 0 && end > start) {
                    jsonStr = jsonStr.substring(start, end + 1);
                }
            }

            // 使用 org.json 或手动处理，这里用简单的键值对提取
            Map<String, Object> structuredData = new HashMap<>();
            String extraNotes = "";

            // 提取 structuredData 块
            int sdStart = jsonStr.indexOf("\"structuredData\"");
            int enStart = jsonStr.indexOf("\"extraNotes\"");
            if (sdStart >= 0) {
                int sdOpen = jsonStr.indexOf('{', sdStart);
                int sdClose = findMatchingBrace(jsonStr, sdOpen);
                if (sdOpen >= 0 && sdClose > sdOpen) {
                    String sdBlock = jsonStr.substring(sdOpen + 1, sdClose).trim();
                    structuredData = parseKeyValuePairs(sdBlock);
                }
            }
            if (enStart >= 0) {
                int colonIdx = jsonStr.indexOf(':', enStart);
                if (colonIdx >= 0) {
                    int quoteStart = jsonStr.indexOf('"', colonIdx);
                    if (quoteStart >= 0) {
                        int quoteEnd = jsonStr.indexOf('"', quoteStart + 1);
                        if (quoteEnd >= 0) {
                            extraNotes = jsonStr.substring(quoteStart + 1, quoteEnd);
                        }
                    }
                }
            }

            result.put("structuredData", structuredData);
            result.put("extraNotes", extraNotes);
        } catch (Exception e) {
            logger.warn("解析截图提取JSON失败，使用原始文本: {}", e.getMessage());
            result.put("extraNotes", jsonStr);
        }

        return result;
    }

    /**
     * 找到匹配的闭合大括号
     */
    private int findMatchingBrace(String s, int openIdx) {
        int depth = 0;
        for (int i = openIdx; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    /**
     * 解析简单的键值对字符串
     */
    private Map<String, Object> parseKeyValuePairs(String text) {
        Map<String, Object> map = new LinkedHashMap<>();
        String[] lines = text.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String line : lines) {
            line = line.trim();
            int colonIdx = line.indexOf(':');
            if (colonIdx < 0) continue;
            String key = line.substring(0, colonIdx).trim().replaceAll("^\"|\"$", "");
            String valueStr = line.substring(colonIdx + 1).trim();
            // 尝试解析为数字
            try {
                if (valueStr.matches("\"?-?\\d+\\.?\\d*\"?")) {
                    valueStr = valueStr.replaceAll("\"", "");
                    if (valueStr.contains(".")) {
                        map.put(key, Double.parseDouble(valueStr));
                    } else {
                        map.put(key, Integer.parseInt(valueStr));
                    }
                } else {
                    map.put(key, valueStr.replaceAll("^\"|\"$", ""));
                }
            } catch (NumberFormatException e) {
                map.put(key, valueStr.replaceAll("^\"|\"$", ""));
            }
        }
        return map;
    }
}
