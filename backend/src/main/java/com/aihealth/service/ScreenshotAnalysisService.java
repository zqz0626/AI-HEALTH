package com.aihealth.service;

import java.util.List;
import java.util.Map;

public interface ScreenshotAnalysisService {

    /**
     * 从截图中提取结构化数据（单张图片）
     * @param imageBase64 图片Base64编码
     * @param contentType 图片MIME类型
     * @param sceneType 场景类型 ("workout" / "sleep")
     * @return 提取的键值对数据，未匹配到对应列的放入extraNotes
     */
    Map<String, Object> analyzeScreenshot(String imageBase64, String contentType, String sceneType);

    /**
     * 从多张截图中提取结构化数据（批量处理）
     * @param imagesBase64 图片Base64编码列表
     * @param contentTypes 图片MIME类型列表
     * @param sceneType 场景类型 ("workout" / "sleep")
     * @return 提取的键值对数据，未匹配到对应列的放入extraNotes
     */
    Map<String, Object> analyzeScreenshots(List<String> imagesBase64, List<String> contentTypes, String sceneType);
}
