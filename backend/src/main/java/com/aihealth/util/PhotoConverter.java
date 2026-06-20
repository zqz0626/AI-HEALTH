package com.aihealth.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * 图片转换工具类
 * 用于将图片字节数组转换为Base64格式的URL
 */
@Component
public class PhotoConverter {

    private static final String BASE64_PREFIX = "data:image/jpeg;base64,";

    /**
     * 将单张图片字节数组转换为Base64 URL
     *
     * @param photoData 图片字节数组
     * @return Base64格式的图片URL，如果photoData为null则返回null
     */
    public String convertToBase64Url(byte[] photoData) {
        if (photoData == null || photoData.length == 0) {
            return null;
        }
        return BASE64_PREFIX + Base64.getEncoder().encodeToString(photoData);
    }

    /**
     * 将多张图片字节数组转换为Base64 URL列表
     *
     * @param photoDataList 图片字节数组列表
     * @return Base64格式的图片URL列表，不会返回null
     */
    public List<String> convertToBase64Urls(List<byte[]> photoDataList) {
        List<String> result = new ArrayList<>();
        if (photoDataList == null || photoDataList.isEmpty()) {
            return result;
        }

        for (byte[] photoData : photoDataList) {
            String url = convertToBase64Url(photoData);
            if (url != null) {
                result.add(url);
            }
        }
        return result;
    }

    /**
     * 通用方法：将包含图片数据的实体列表转换为Base64 URL列表
     *
     * @param photos      图片实体列表
     * @param dataExtractor 数据提取函数
     * @param <T>         实体类型
     * @return Base64格式的图片URL列表
     */
    public <T> List<String> convertPhotos(List<T> photos, PhotoDataExtractor<T> dataExtractor) {
        List<String> result = new ArrayList<>();
        if (photos == null || photos.isEmpty()) {
            return result;
        }

        for (T photo : photos) {
            byte[] photoData = dataExtractor.extract(photo);
            String url = convertToBase64Url(photoData);
            if (url != null) {
                result.add(url);
            }
        }
        return result;
    }

    /**
     * 图片数据提取接口
     */
    @FunctionalInterface
    public interface PhotoDataExtractor<T> {
        byte[] extract(T photo);
    }
}