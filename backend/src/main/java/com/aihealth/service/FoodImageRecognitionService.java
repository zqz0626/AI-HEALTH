package com.aihealth.service;

import java.util.List;
import java.util.Map;

public interface FoodImageRecognitionService {

    /**
     * 从食物照片中识别食物并估算热量（单张图片）
     * @param imageBase64 图片Base64编码
     * @param contentType 图片MIME类型
     * @return 识别结果，包含foodItems列表和extraNotes
     */
    Map<String, Object> recognizeFood(String imageBase64, String contentType);

    /**
     * 从多张食物照片中识别食物并估算热量（批量处理）
     * @param imagesBase64 图片Base64编码列表
     * @param contentTypes 图片MIME类型列表
     * @return 识别结果，包含foodItems列表和extraNotes
     */
    Map<String, Object> recognizeFoods(List<String> imagesBase64, List<String> contentTypes);
}
