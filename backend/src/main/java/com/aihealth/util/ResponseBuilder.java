package com.aihealth.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 响应构建工具类
 * 用于统一构建Controller返回的Map响应结构
 */
@Component
public class ResponseBuilder {

    private final PhotoConverter photoConverter;

    public ResponseBuilder(PhotoConverter photoConverter) {
        this.photoConverter = photoConverter;
    }

    /**
     * 创建基础响应Map
     *
     * @return 空的HashMap实例
     */
    public Map<String, Object> createBaseResponse() {
        return new HashMap<>();
    }

    /**
     * 添加图片列表到响应Map
     *
     * @param response   响应Map
     * @param photos     图片实体列表
     * @param dataExtractor 图片数据提取器
     * @param <T>        图片实体类型
     */
    public <T> void addPhotosToResponse(Map<String, Object> response, List<T> photos,
                                        PhotoConverter.PhotoDataExtractor<T> dataExtractor) {
        if (photos != null && !photos.isEmpty()) {
            List<String> photoUrls = photoConverter.convertPhotos(photos, dataExtractor);
            response.put("photos", photoUrls);
        } else {
            response.put("photos", new ArrayList<>());
        }
    }

    /**
     * 创建包含图片的响应Map（简化版）
     *
     * @param photos     图片实体列表
     * @param dataExtractor 图片数据提取器
     * @param <T>        图片实体类型
     * @return 包含photos字段的Map
     */
    public <T> Map<String, Object> createPhotoResponse(List<T> photos,
                                                       PhotoConverter.PhotoDataExtractor<T> dataExtractor) {
        Map<String, Object> response = createBaseResponse();
        addPhotosToResponse(response, photos, dataExtractor);
        return response;
    }

    /**
     * 创建错误响应
     *
     * @param errorMessage 错误信息
     * @return 包含error字段的Map
     */
    public Map<String, Object> createErrorResponse(String errorMessage) {
        Map<String, Object> response = createBaseResponse();
        response.put("error", errorMessage);
        return response;
    }

    /**
     * 创建成功响应
     *
     * @param message 成功消息
     * @return 包含success和message字段的Map
     */
    public Map<String, Object> createSuccessResponse(String message) {
        Map<String, Object> response = createBaseResponse();
        response.put("success", true);
        response.put("message", message);
        return response;
    }
}