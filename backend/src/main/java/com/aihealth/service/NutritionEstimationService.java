package com.aihealth.service;

import java.util.List;
import java.util.Map;

/**
 * 根据食物名称和分量，通过 AI 估算营养成分（碳水、蛋白质、脂肪）
 */
public interface NutritionEstimationService {

    /**
     * 估算饮食记录的营养数据
     * @param foodItems 食物项列表，每项含 name、amount
     * @return 估算结果：totalCarbs, totalProtein, totalFat (单位：克)
     */
    Map<String, Double> estimateNutrition(List<Map<String, Object>> foodItems);
}
