package com.aihealth.service.impl;

import com.aihealth.entity.HealthAnalysisRecord;
import com.aihealth.repository.HealthAnalysisRecordRepository;
import com.aihealth.service.AiHealthAnalysisService;
import com.aihealth.service.FoodRecordSummaryService;
import com.aihealth.service.MoodRecordSummaryService;
import com.aihealth.service.SleepRecordSummaryService;
import com.aihealth.service.WeightRecordSummaryService;
import com.aihealth.service.WorkoutSummaryService;
import com.aihealth.service.UserService;
import com.aihealth.service.NotificationService;
import com.aihealth.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Date;

@Service
public class AiHealthAnalysisServiceImpl implements AiHealthAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(AiHealthAnalysisServiceImpl.class);

    @Autowired
    private HealthAnalysisRecordRepository healthAnalysisRecordRepository;

    @Autowired
    private FoodRecordSummaryService foodRecordSummaryService;

    @Autowired
    private MoodRecordSummaryService moodRecordSummaryService;

    @Autowired
    private SleepRecordSummaryService sleepRecordSummaryService;

    @Autowired
    private WeightRecordSummaryService weightRecordSummaryService;

    @Autowired
    private WorkoutSummaryService workoutSummaryService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @Value("${ai.api.url:}")
    private String aiApiUrl;

    @Value("${ai.api.key:}")
    private String aiApiKey;

    @Value("${ai.analysis.model:DeepSeek-V4-Pro}")
    private String aiAnalysisModel;

    @SuppressWarnings({ "null", "unchecked", "rawtypes" })
    @Override
    public Map<String, Object> generateHealthAnalysis(String username, String startDate, String endDate) {
        // 参数验证
        if (username == null || username.trim().isEmpty()) {
            logger.error("用户名不能为空");
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (startDate == null || startDate.trim().isEmpty()) {
            logger.error("开始日期不能为空");
            throw new IllegalArgumentException("开始日期不能为空");
        }
        if (endDate == null || endDate.trim().isEmpty()) {
            logger.error("结束日期不能为空");
            throw new IllegalArgumentException("结束日期不能为空");
        }
        if (aiApiUrl == null || aiApiUrl.trim().isEmpty()) {
            logger.error("AI API URL未配置");
            throw new IllegalStateException("AI API URL未配置");
        }
        if (aiApiKey == null || aiApiKey.trim().isEmpty()) {
            logger.error("AI API Key未配置");
            throw new IllegalStateException("AI API Key未配置");
        }

        // 1. 获取所有健康数据
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("food", foodRecordSummaryService.getFoodRecordSummary(username, startDate, endDate));

        Map<?, ?> moodData = moodRecordSummaryService.getMoodRecordSummary(username, startDate, endDate);
        healthData.put("mood", moodData);
        logger.debug("情绪数据: {}", moodData);
        healthData.put("sleep", sleepRecordSummaryService.getSleepRecordSummary(username, startDate, endDate));
        healthData.put("weight", weightRecordSummaryService.getWeightRecordSummary(username, startDate, endDate));
        healthData.put("workout", workoutSummaryService.getWorkoutSummary(username, startDate, endDate));

        // 获取用户分析备注
        User user = userService.getUserInfo(username);
        String analysisNotes = user != null ? user.getAnalysisNotes() : null;

        // 计算BMI并加入健康数据
        if (user != null && user.getHeight() != null && user.getWeight() != null
                && user.getHeight() > 0 && user.getWeight() > 0) {
            double heightM = user.getHeight() / 100.0;
            double bmi = user.getWeight() / (heightM * heightM);
            healthData.put("bmi", String.format("%.1f", bmi));
            healthData.put("height", user.getHeight());
            healthData.put("weight_kg", user.getWeight());
        }

        // 2. 构建AI API请求
        Map<String, Object> result = new HashMap<>();
        try {
            // 构建提示词
            String prompt = buildPrompt(healthData, startDate, endDate, analysisNotes);
            logger.debug("AI Analysis Prompt: {}", prompt);

            // 构建请求体
            Map<String, Object> requestData = new HashMap<>();
            requestData.put("model", aiAnalysisModel);
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            messages.add(message);
            requestData.put("messages", messages);
            requestData.put("max_tokens", 4000);
            requestData.put("temperature", 0.5);

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + aiApiKey);

            // 创建请求实体
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestData, headers);

            // 发送请求
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(120000); // 连接超时120秒
            factory.setReadTimeout(120000);    // 读取超时120秒
            RestTemplate restTemplate = new RestTemplate(factory);

            // 允许HTTP连接（非HTTPS）
            restTemplate.getInterceptors().add((request, body, execution) -> {
                // 跳过SSL验证（仅用于开发环境）
                return execution.execute(request, body);
            });

            logger.debug("AI Analysis Request: {}", requestData);
            logger.debug("API URL: {}", aiApiUrl + "/chat/completions");

            // 调用讯飞MaaS API
            ResponseEntity<Map> responseEntity = restTemplate.exchange(
                    aiApiUrl + "/chat/completions",
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );

            logger.debug("AI Analysis Response: {}", responseEntity.getBody());

            // 处理响应
            Map<String, Object> response = responseEntity.getBody();
            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    if (choice.containsKey("message")) {
                        Map<String, Object> messageObj = (Map<String, Object>) choice.get("message");
                        if (messageObj.containsKey("content")) {
                            String content = (String) messageObj.get("content");
                            logger.debug("AI Analysis Content: {}", content);
                            result.put("analysis", content);
                            result.put("healthLevel", calculateHealthLevel(content));
                        } else {
                            // 处理响应格式异常
                            logger.error("AI Analysis Error: Invalid response format - content is null");
                            throw new RuntimeException("Invalid response format: content is null");
                        }
                    } else {
                        // 处理响应格式异常
                        logger.error("AI Analysis Error: Invalid response format - message is null");
                        throw new RuntimeException("Invalid response format: message is null");
                    }
                } else {
                    // 处理响应为空的情况
                    logger.error("AI Analysis Error: Response choices is empty");
                    throw new RuntimeException("Invalid response: choices is empty");
                }
            } else {
                // 处理响应为空的情况
                logger.error("AI Analysis Error: Response is null or missing choices");
                throw new RuntimeException("Invalid response: null or missing choices");
            }
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            logger.error("AI Analysis HTTP Error: {} - {}", e.getStatusCode(), e.getMessage());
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
        } catch (org.springframework.web.client.ResourceAccessException e) {
            logger.error("AI Analysis Network Error: {}", e.getMessage());
            throw new RuntimeException("网络连接失败，请检查网络连接");
        } catch (Exception e) {
            logger.error("AI Analysis Error: {}", e.getMessage(), e);
            // 不设置默认回复，直接抛出异常
            throw new RuntimeException("AI分析失败: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * 构建健康分析提示词
     */
    private String buildPrompt(Map<String, Object> healthData, String startDate, String endDate, String analysisNotes) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("# 健康分析师\n\n");
        prompt.append("你是一位专业健康分析师，请基于以下数据生成简洁、实用的健康报告。\n\n");
        prompt.append("**分析周期**：").append(startDate).append(" ~ " + endDate).append("\n\n");
        
        // 添加BMI等身体指标
        if (healthData.containsKey("bmi")) {
            prompt.append("**用户身体指标**：身高").append(healthData.get("height")).append("cm，体重")
                  .append(healthData.get("weight_kg")).append("kg，BMI=").append(healthData.get("bmi"));
            double bmi = Double.parseDouble((String) healthData.get("bmi"));
            if (bmi < 18.5) {
                prompt.append("（偏瘦）");
            } else if (bmi < 24) {
                prompt.append("（正常）");
            } else if (bmi < 28) {
                prompt.append("（偏胖）");
            } else {
                prompt.append("（肥胖）");
            }
            prompt.append("。请在分析中结合BMI给出体重管理建议。\n\n");
        }
        
        // 添加用户分析备注
        if (analysisNotes != null && !analysisNotes.trim().isEmpty()) {
            prompt.append("**用户分析备注**：").append(analysisNotes).append("\n\n");
        }
        
        prompt.append("**重要说明**：\n");
        prompt.append("1. 没有记录的数据并不是不存在，而是用户没有记录，**不要因为缺少记录而扣分**\n");
        prompt.append("2. 基于现有数据进行分析，对于缺少数据的维度，给出合理的建议即可\n");
        prompt.append("3. 保持客观中立的分析态度，不要因为数据不完整而给出负面评价\n");
        prompt.append("4. 请结合用户的分析备注进行分析，考虑用户的病史、目标等特殊情况\n");
        prompt.append("5. **异常数据过滤**：如果某条记录存在明显不合理的数据（如单餐热量超过5000千卡、一顿饭超过50个食物、运动时长超过24小时连续、单次运动消耗超过10000千卡、睡眠超过20小时等），请在分析中标注并使用合理范围估算，不要直接引用异常值\n\n");

        // 添加饮食数据
        Object foodDataObj = healthData.get("food");
        if (foodDataObj instanceof Map) {
            Map<?, ?> foodData = (Map<?, ?>) foodDataObj;
            prompt.append("**饮食**：").append(foodData.get("totalRecords")).append("条记录，");
            prompt.append(foodData.get("totalCalories")).append("千卡\n");
            
            // 添加详细的饮食记录
            List<?> dailyRecords = (List<?>) foodData.get("dailyRecords");
            if (dailyRecords != null && !dailyRecords.isEmpty()) {
                for (Object dayRecordObj : dailyRecords) {
                    if (dayRecordObj instanceof Map) {
                        Map<?, ?> dayRecord = (Map<?, ?>) dayRecordObj;
                        prompt.append("  - " + dayRecord.get("date") + "：");
                        
                        List<?> meals = (List<?>) dayRecord.get("meals");
                        if (meals != null && !meals.isEmpty()) {
                            for (Object mealObj : meals) {
                                if (mealObj instanceof Map) {
                                    Map<?, ?> meal = (Map<?, ?>) mealObj;
                                    prompt.append(meal.get("mealType") + " ");
                                    
                                    List<?> foodItems = (List<?>) meal.get("foodItems");
                                    if (foodItems != null && !foodItems.isEmpty()) {
                                        for (Object foodItemObj : foodItems) {
                                            if (foodItemObj instanceof Map) {
                                                Map<?, ?> foodItem = (Map<?, ?>) foodItemObj;
                                                prompt.append(foodItem.get("name"));
                                                if (foodItem.get("amount") != null) {
                                                    prompt.append("(" + foodItem.get("amount") + ")");
                                                }
                                                prompt.append("、");
                                            }
                                        }
                                        // 移除最后一个顿号
                                        int length = prompt.length();
                                        if (length > 0 && prompt.charAt(length - 1) == '、') {
                                            prompt.setLength(length - 1);
                                        }
                                    }
                                    prompt.append("，");
                                }
                            }
                            // 移除最后一个逗号
                            int length = prompt.length();
                            if (length > 0 && prompt.charAt(length - 1) == '，') {
                                prompt.setLength(length - 1);
                            }
                        }
                        prompt.append("\n");
                    }
                }
            }
        } else {
            prompt.append("**饮食**：无记录\n");
        }
        prompt.append("*（注：饮食记录备注中如含[AI识图]标记，代表该数据来自食物照片AI识别，食物名称和估算热量已自动填充。）*\n\n");

        // 添加运动数据
        Object workoutDataObj = healthData.get("workout");
        if (workoutDataObj instanceof Map) {
            Map<?, ?> workoutData = (Map<?, ?>) workoutDataObj;
            prompt.append("**运动**：").append(workoutData.get("totalRecords")).append("条记录，");
            prompt.append("消耗").append(workoutData.get("totalCalories")).append("千卡\n");
            
            // 添加详细的运动记录
            List<?> dailyRecords = (List<?>) workoutData.get("dailyRecords");
            if (dailyRecords != null && !dailyRecords.isEmpty()) {
                for (Object dayRecordObj : dailyRecords) {
                    if (dayRecordObj instanceof Map) {
                        Map<?, ?> dayRecord = (Map<?, ?>) dayRecordObj;
                        prompt.append("  - " + dayRecord.get("date") + "：");
                        
                        List<?> workouts = (List<?>) dayRecord.get("workouts");
                        if (workouts != null && !workouts.isEmpty()) {
                            for (Object workoutObj : workouts) {
                                if (workoutObj instanceof Map) {
                                    Map<?, ?> workout = (Map<?, ?>) workoutObj;
                                    prompt.append(workout.get("recordName") + " ");
                                    
                                    List<?> exerciseItems = (List<?>) workout.get("exerciseItems");
                                    if (exerciseItems != null && !exerciseItems.isEmpty()) {
                                        for (Object exerciseItemObj : exerciseItems) {
                                            if (exerciseItemObj instanceof Map) {
                                                Map<?, ?> exerciseItem = (Map<?, ?>) exerciseItemObj;
                                                prompt.append(exerciseItem.get("exerciseType"));
                                                if (exerciseItem.get("measurement") != null) {
                                                    prompt.append("(" + exerciseItem.get("measurement") + ")");
                                                }
                                                prompt.append("、");
                                            }
                                        }
                                        // 移除最后一个顿号
                                        int length = prompt.length();
                                        if (length > 0 && prompt.charAt(length - 1) == '、') {
                                            prompt.setLength(length - 1);
                                        }
                                    }
                                    prompt.append("，");
                                }
                            }
                            // 移除最后一个逗号
                            int length = prompt.length();
                            if (length > 0 && prompt.charAt(length - 1) == '，') {
                                prompt.setLength(length - 1);
                            }
                        }
                        prompt.append("\n");
                    }
                }
            }
        } else {
            prompt.append("**运动**：无记录\n");
        }
        prompt.append("*（注：运动记录备注中如含[截图提取]标记，代表该数据来自可穿戴设备截图识别，精度更高，分析时请优先参考。）*\n\n");

        // 添加睡眠数据
        Object sleepDataObj = healthData.get("sleep");
        if (sleepDataObj instanceof Map) {
            Map<?, ?> sleepData = (Map<?, ?>) sleepDataObj;
            prompt.append("**睡眠**：").append(sleepData.get("totalRecords")).append("条记录，");
            prompt.append("平均").append(sleepData.get("avgDuration")).append("小时\n");
            
            // 添加详细的睡眠记录
            List<?> dailyRecords = (List<?>) sleepData.get("dailyRecords");
            if (dailyRecords != null && !dailyRecords.isEmpty()) {
                for (Object dayRecordObj : dailyRecords) {
                    if (dayRecordObj instanceof Map) {
                        Map<?, ?> dayRecord = (Map<?, ?>) dayRecordObj;
                        prompt.append("  - " + dayRecord.get("date") + "：");
                        
                        List<?> sleeps = (List<?>) dayRecord.get("sleeps");
                        if (sleeps != null && !sleeps.isEmpty()) {
                            for (Object sleepObj : sleeps) {
                                if (sleepObj instanceof Map) {
                                    Map<?, ?> sleep = (Map<?, ?>) sleepObj;
                                    prompt.append(sleep.get("recordName") + " ");
                                    prompt.append(sleep.get("duration") + "小时 ");
                                    prompt.append(sleep.get("sleepQuality") + "，");
                                }
                            }
                            // 移除最后一个逗号
                            int length = prompt.length();
                            if (length > 0 && prompt.charAt(length - 1) == '，') {
                                prompt.setLength(length - 1);
                            }
                        }
                        prompt.append("\n");
                    }
                }
            }
        } else {
            prompt.append("**睡眠**：无记录\n");
        }
        prompt.append("*（注：睡眠记录备注中如含[截图提取]标记，代表该数据来自可穿戴设备截图识别，精度更高，分析时请优先参考。）*\n\n");

        // 添加情绪数据
        Object moodDataObj = healthData.get("mood");
        if (moodDataObj instanceof Map) {
            Map<?, ?> moodData = (Map<?, ?>) moodDataObj;
            Object totalRecordsObj = moodData.get("totalRecords");
            int totalRecords = totalRecordsObj != null ? ((Number) totalRecordsObj).intValue() : 0;
            prompt.append("**情绪**：").append(totalRecords).append("条记录");

            // 添加情绪分布数据
            List<?> dailyRecords = (List<?>) moodData.get("dailyRecords");
            if (dailyRecords != null && !dailyRecords.isEmpty()) {
                Map<String, Integer> overallMoodCount = new HashMap<>();
                for (Object dayRecordObj : dailyRecords) {
                    if (dayRecordObj instanceof Map) {
                        Map<?, ?> dayRecord = (Map<?, ?>) dayRecordObj;
                        Map<?, ?> moodCount = (Map<?, ?>) dayRecord.get("moodCount");
                        if (moodCount != null) {
                            for (Object entryObj : moodCount.entrySet()) {
                                if (entryObj instanceof Map.Entry) {
                                    Map.Entry<?, ?> entry = (Map.Entry<?, ?>) entryObj;
                                    Object keyObj = entry.getKey();
                                    Object valueObj = entry.getValue();
                                    if (keyObj != null && valueObj != null) {
                                        String mood = keyObj.toString();
                                        int count = 0;
                                        if (valueObj instanceof Number) {
                                            count = ((Number) valueObj).intValue();
                                        } else if (valueObj instanceof String) {
                                            try {
                                                count = Integer.parseInt(valueObj.toString());
                                            } catch (NumberFormatException e) {
                                                // 忽略无效的数值
                                            }
                                        }
                                        if (count > 0) {
                                            overallMoodCount.put(mood, overallMoodCount.getOrDefault(mood, 0) + count);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!overallMoodCount.isEmpty()) {
                    prompt.append("，分布：");
                    for (Map.Entry<String, Integer> entry : overallMoodCount.entrySet()) {
                        prompt.append(entry.getKey()).append(entry.getValue()).append("次，");
                    }
                    // 移除最后一个逗号
                    int length = prompt.length();
                    if (length > 0 && prompt.charAt(length - 1) == '，') {
                        prompt.setLength(length - 1);
                    }
                }
            }
            prompt.append("\n");
        } else {
            prompt.append("**情绪**：无记录\n");
        }

        // 添加体重数据
        Object weightDataObj = healthData.get("weight");
        if (weightDataObj instanceof Map) {
            Map<?, ?> weightData = (Map<?, ?>) weightDataObj;
            prompt.append("**体重**：").append(weightData.get("totalRecords")).append("条记录\n");
            
            // 添加详细的体重记录
            List<?> dailyRecords = (List<?>) weightData.get("dailyRecords");
            if (dailyRecords != null && !dailyRecords.isEmpty()) {
                for (Object dayRecordObj : dailyRecords) {
                    if (dayRecordObj instanceof Map) {
                        Map<?, ?> dayRecord = (Map<?, ?>) dayRecordObj;
                        prompt.append("  - " + dayRecord.get("date") + "：");
                        prompt.append("平均" + dayRecord.get("avgWeight") + "kg");
                        prompt.append(" (最小" + dayRecord.get("minWeight") + "kg，最大" + dayRecord.get("maxWeight") + "kg)");
                        prompt.append("\n");
                    }
                }
            }
        } else {
            prompt.append("**体重**：无记录\n");
        }

        prompt.append("\n---\n\n");
        prompt.append("## 输出要求\n\n");
        prompt.append("**内容范围**：包含以下内容，篇幅适中\n\n");
        prompt.append("1. **综合健康分析**：详细分析整体健康状况，涵盖饮食、运动、睡眠、情绪、体重五个方面，并进行总结\n");
        prompt.append("2. **健康评价**：使用优良中差等级制，附详细依据，每个维度都要给出具体评价\n");
        prompt.append("3. **个性化健康建议**：针对饮食、运动、睡眠、情绪等方面给出具体可操作的建议\n");
        prompt.append("4. **改进方向**：指出需要关注的风险点和对以后的建议\n\n");
        prompt.append("**格式规范要求**：\n");
        prompt.append("1. **严格按照指定格式返回**，不得修改标题或格式\n");
        prompt.append("2. **仅返回指定内容**，不得添加额外信息\n");
        prompt.append("3. **所有部分必须有内容**，不得留空\n");
        prompt.append("4. **语言简洁明了**，逻辑清晰，避免专业术语\n");
        prompt.append("5. **建议具体可操作**，基于提供数据，不得虚构\n");
        prompt.append("6. **使用段落形式**，不再使用分点列表，将内容整合为连贯的段落\n");
        prompt.append("7. **格式正确**，包括换行、缩进、标点符号\n\n");

        prompt.append("**健康评价体系**：\n");
        prompt.append("1. **评价维度与标准**：\n");
        prompt.append("   - 饮食健康：评估营养均衡性、食物多样性、热量控制、记录完整性\n");
        prompt.append("   - 运动健康：评估运动频率、运动强度、运动时长、运动多样性\n");
        prompt.append("   - 睡眠质量：评估睡眠时长、睡眠规律性、睡眠质量、入睡时间\n");
        prompt.append("   - 情绪状态：评估情绪稳定性、积极情绪占比、压力管理、情绪记录完整性\n");
        prompt.append("   - 体重管理：评估体重记录规律性、体重变化趋势、BMI健康范围\n\n");
        prompt.append("2. **评价等级定义**：\n");
        prompt.append("   - 优秀：该维度表现优异，符合健康标准，无需改进\n");
        prompt.append("   - 良好：该维度表现较好，基本符合健康标准，有轻微改进空间\n");
        prompt.append("   - 一般：该维度表现一般，部分符合健康标准，需要一定改进\n");
        prompt.append("   - 需改善：该维度表现较差，不符合健康标准，需要重点改进\n\n");
        prompt.append("3. **评价原则**：\n");
        prompt.append("   - 基于实际记录数据进行客观评价\n");
        prompt.append("   - 缺少记录不代表不健康，应基于已有数据评价\n");
        prompt.append("   - 各维度独立评价，不互相影响\n");
        prompt.append("   - 综合评价基于各维度表现的综合判断\n\n");
        prompt.append("4. **输出要求**：\n");
        prompt.append("   - 严格按照指定格式返回评价，使用【】括号标注评价等级\n");
        prompt.append("   - 每个维度必须给出明确的评价等级（优秀/良好/一般/需改善）\n");
        prompt.append("   - 必须提供详细的评价依据和具体说明\n");
        prompt.append("   - 综合评价必须与各维度评价逻辑一致\n");
        prompt.append("   - **必须输出免责声明**，不得省略\n\n");

        prompt.append("## 格式规范\n\n");
        prompt.append("**请严格按照以下格式返回内容，不得添加任何额外的标题、段落或格式！**\n");
        prompt.append("**必须完全按照指定的标题结构和格式返回，包括所有标题和子标题！**\n");
        prompt.append("**必须保持所有标题的层级关系和格式不变！**\n");
        prompt.append("**必须为每个部分提供完整的内容，不得留空！**\n");
        prompt.append("**以下是格式模板，仅作为结构参考，请勿输出模板中的示例文本！**\n\n");
        prompt.append("```\n");
        prompt.append("# 健康分析报告\n\n");
        
        prompt.append("## 健康分析\n");
        prompt.append("### 饮食\n");
        prompt.append("[详细描述饮食状况]\n\n");
        prompt.append("### 运动\n");
        prompt.append("[详细描述运动状况]\n\n");
        prompt.append("### 睡眠\n");
        prompt.append("[详细描述睡眠状况]\n\n");
        prompt.append("### 情绪\n");
        prompt.append("[详细描述情绪状况]\n\n");
        prompt.append("### 体重\n");
        prompt.append("[详细描述体重状况]\n\n");
        prompt.append("### 总结\n");
        prompt.append("[综合分析整体健康状况]\n\n");
        
        prompt.append("## 健康评价\n\n");
        prompt.append("### 饮食健康：【评价等级】\n");
        prompt.append("**评价依据**：[基于饮食记录的具体评价依据]\n\n");
        prompt.append("**具体说明**：[详细描述饮食状况并给出评价理由]\n\n");
        prompt.append("### 运动健康：【评价等级】\n");
        prompt.append("**评价依据**：[基于运动记录的具体评价依据]\n\n");
        prompt.append("**具体说明**：[详细描述运动状况并给出评价理由]\n\n");
        prompt.append("### 睡眠质量：【评价等级】\n");
        prompt.append("**评价依据**：[基于睡眠记录的具体评价依据]\n\n");
        prompt.append("**具体说明**：[详细描述睡眠状况并给出评价理由]\n\n");
        prompt.append("### 情绪状态：【评价等级】\n");
        prompt.append("**评价依据**：[基于情绪记录的具体评价依据]\n\n");
        prompt.append("**具体说明**：[详细描述情绪状况并给出评价理由]\n\n");
        prompt.append("### 体重管理：【评价等级】\n");
        prompt.append("**评价依据**：[基于体重记录的具体评价依据]\n\n");
        prompt.append("**具体说明**：[详细描述体重状况并给出评价理由]\n\n");
        prompt.append("### 综合评价：【评价等级】\n");
        prompt.append("**评价逻辑**：[基于各维度评价结果的综合分析]\n\n");
        prompt.append("**综合说明**：[总结整体健康状况]\n\n");
        
        prompt.append("## 个性化健康建议\n\n");
        prompt.append("### 饮食\n");
        prompt.append("[具体可操作的饮食建议]\n\n");
        prompt.append("### 运动\n");
        prompt.append("[具体可操作的运动建议]\n\n");
        prompt.append("### 睡眠\n");
        prompt.append("[具体可操作的睡眠建议]\n\n");
        prompt.append("### 情绪\n");
        prompt.append("[具体可操作的情绪管理建议]\n\n");
        prompt.append("### 体重\n");
        prompt.append("[具体可操作的体重管理建议]\n\n");
        
        prompt.append("## 改进方向\n");
        prompt.append("### 风险提示\n");
        prompt.append("[需要关注的风险点]\n\n");
        prompt.append("### 建议\n");
        prompt.append("[对以后的建议]\n\n");
        prompt.append("## 免责声明\n");
        prompt.append("本报告仅基于提供的数据，不构成医疗建议。请咨询专业医生获取专业的医疗建议。\n");
        prompt.append("```\n\n");
        prompt.append("**重要提醒**：请根据上述格式模板生成实际内容，替换所有[占位符]为具体的分析和建议内容，不要输出模板中的占位符文本！\n\n");

        return prompt.toString();
    }



    /**
     * 计算健康等级
     */
    private String calculateHealthLevel(String analysis) {
        // 首先尝试提取综合评价
        Pattern pattern = Pattern.compile("综合评价[:：]?\\s*【?([优秀良好一般需改善]+)】?");
        Matcher matcher = pattern.matcher(analysis);

        if (matcher.find()) {
            return matcher.group(1);
        }

        // 如果没有找到综合评价，尝试基于各个维度的评价计算综合等级
        Map<String, Integer> levelScores = new HashMap<>();
        levelScores.put("优秀", 4);
        levelScores.put("良好", 3);
        levelScores.put("一般", 2);
        levelScores.put("需改善", 1);

        Pattern dimensionPattern = Pattern.compile("[\u4e00-\u9fa5]+健康[:：]?\s*【?([优秀良好一般需改善]+)】?");
        Matcher dimensionMatcher = dimensionPattern.matcher(analysis);

        int totalScore = 0;
        int count = 0;

        while (dimensionMatcher.find()) {
            String level = dimensionMatcher.group(1);
            if (levelScores.containsKey(level)) {
                totalScore += levelScores.get(level);
                count++;
            }
        }

        if (count > 0) {
            double avgScore = (double) totalScore / count;
            // 四舍五入到最接近的整数
            int roundedScore = (int) Math.round(avgScore);
            // 确保分数在有效范围内
            roundedScore = Math.max(1, Math.min(4, roundedScore));
            for (Map.Entry<String, Integer> entry : levelScores.entrySet()) {
                if (entry.getValue() == roundedScore) {
                    return entry.getKey();
                }
            }
        }

        // 如果没有找到评价，返回默认值
        return "未评价";
    }



    @Override
    public Long saveAnalysisRecord(String username, String startDate, String endDate, Map<String, Object> analysisResult) {
        HealthAnalysisRecord record = new HealthAnalysisRecord();
        record.setUsername(username);
        record.setStartDate(startDate);
        record.setEndDate(endDate);
        record.setAnalysisContent((String) analysisResult.get("analysis"));
        
        // 设置健康等级
        String healthLevel = (String) analysisResult.get("healthLevel");
        record.setHealthLevel(healthLevel);
        
        record.setCreatedAt(new Date());
        record.setFavorited(false);
        
        // 设置分析日期（格式：yyyy-MM-dd ~ yyyy-MM-dd）
        String analysisDate = analysisResult.get("analysisDate") != null ? 
            (String) analysisResult.get("analysisDate") : 
            formatDateRange(startDate, endDate);
        record.setAnalysisDate(analysisDate);

        HealthAnalysisRecord saved = healthAnalysisRecordRepository.save(record);

        // 分析成功后发送通知
        try {
            String assistantName = "AI小助手";
            try {
                User user = userService.getUserInfo(username);
                if (user != null && user.getAiAssistantName() != null && !user.getAiAssistantName().trim().isEmpty()) {
                    assistantName = user.getAiAssistantName().trim();
                }
            } catch (Exception userEx) {
                logger.warn("获取用户AI助手名称失败，使用默认名称: {}", userEx.getMessage());
            }
            String notificationTitle = assistantName + " · 健康分析报告已生成";
            String analysisDateRange = saved.getAnalysisDate() != null && !saved.getAnalysisDate().isEmpty()
                    ? saved.getAnalysisDate()
                    : formatDateRange(startDate, endDate);
            String notificationHealthLevel = saved.getHealthLevel() != null ? saved.getHealthLevel() : "未评价";
            String notificationContent = String.format(
                    "你的健康分析报告（%s）已生成完毕，综合评价为【%s】。" +
                    "报告基于你近期的饮食、运动、睡眠、情绪和体重数据生成，" +
                    "包含了详细的健康评价、个性化建议和改进方向。" +
                    "点击通知可以查看完整报告详情。",
                    analysisDateRange, notificationHealthLevel);
            notificationService.createNotification(username, notificationTitle, notificationContent, "report", saved.getId());
        } catch (Exception e) {
            logger.error("发送健康分析通知失败: {}", e.getMessage(), e);
        }

        return saved.getId();
    }
    
    private String formatDateRange(String startDate, String endDate) {
        try {
            java.time.LocalDateTime start = java.time.LocalDateTime.parse(startDate.substring(0, 10) + "T00:00:00");
            java.time.LocalDateTime end = java.time.LocalDateTime.parse(endDate.substring(0, 10) + "T00:00:00");
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
            return start.format(formatter) + " ~ " + end.format(formatter);
        } catch (Exception e) {
            return startDate.substring(0, 10) + " ~ " + endDate.substring(0, 10);
        }
    }

    @Override
    public List<HealthAnalysisRecord> getAnalysisHistory(String username) {
        return healthAnalysisRecordRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    @Override
    public List<HealthAnalysisRecord> getFavoritedRecords(String username) {
        return healthAnalysisRecordRepository.findByUsernameAndFavoritedTrueOrderByCreatedAtDesc(username);
    }

    @Override
    public HealthAnalysisRecord toggleFavorite(Long id, boolean favorited) {
        if (id == null) {
            return null;
        }
        Optional<HealthAnalysisRecord> recordOpt = healthAnalysisRecordRepository.findById(id);
        if (recordOpt.isPresent()) {
            HealthAnalysisRecord record = recordOpt.get();
            record.setFavorited(favorited);
            return healthAnalysisRecordRepository.save(record);
        }
        return null;
    }

    @Override
    public void deleteRecord(Long id) {
        if (id != null) {
            healthAnalysisRecordRepository.deleteById(id);
        }
    }

    @Override
    public void batchDeleteRecords(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            healthAnalysisRecordRepository.deleteAllById(ids);
        }
    }

    @Override
    public void deleteUnfavoritedRecords(String username) {
        healthAnalysisRecordRepository.deleteByUsernameAndFavoritedFalse(username);
    }

    @Override
    @SuppressWarnings("null")
    public HealthAnalysisRecord updateRecord(Long recordId, Map<String, Object> record) {
        if (recordId == null) {
            return null;
        }
        Optional<HealthAnalysisRecord> recordOpt = healthAnalysisRecordRepository.findById(recordId);
        if (recordOpt.isPresent()) {
            HealthAnalysisRecord healthAnalysisRecord = recordOpt.get();
            
            // 更新生成时间
            if (record.containsKey("createdAt")) {
                try {
                    String createdAtStr = (String) record.get("createdAt");
                    if (createdAtStr != null && !createdAtStr.trim().isEmpty()) {
                        // 解析日期字符串
                        java.time.LocalDateTime dateTime = java.time.LocalDateTime.parse(createdAtStr);
                        healthAnalysisRecord.setCreatedAt(java.sql.Timestamp.valueOf(dateTime));
                    }
                } catch (Exception e) {
                    // 日期解析失败，忽略
                    e.printStackTrace();
                }
            }
            
            // 更新备注
            if (record.containsKey("notes")) {
                healthAnalysisRecord.setNotes((String) record.get("notes"));
            }
            
            // 由于已经检查了recordOpt.isPresent()，healthAnalysisRecord一定不为null
            return healthAnalysisRecordRepository.save(healthAnalysisRecord);
        }
        return null;
    }

    @Override
    public List<HealthAnalysisRecord> getAnalysisByHealthLevel(String username, String healthLevel) {
        return healthAnalysisRecordRepository.findByUsernameAndHealthLevelOrderByCreatedAtDesc(username, healthLevel);
    }
}
