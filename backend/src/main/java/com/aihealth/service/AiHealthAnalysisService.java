package com.aihealth.service;

import com.aihealth.entity.HealthAnalysisRecord;
import java.util.List;
import java.util.Map;

public interface AiHealthAnalysisService {
    /**
     * 生成AI健康分析报告
     * @param username 用户名
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分析报告
     */
    Map<String, Object> generateHealthAnalysis(String username, String startDate, String endDate);

    /**
     * 保存健康分析记录
     * @param username 用户名
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param analysisResult 分析结果
     * @return 保存后的记录ID
     */
    Long saveAnalysisRecord(String username, String startDate, String endDate, Map<String, Object> analysisResult);

    /**
     * 获取用户的健康分析历史记录
     * @param username 用户名
     * @return 分析记录列表
     */
    List<HealthAnalysisRecord> getAnalysisHistory(String username);

    /**
     * 切换分析记录的收藏状态
     * @param recordId 记录ID
     * @param favorited 是否收藏
     * @return 更新后的记录
     */
    HealthAnalysisRecord toggleFavorite(Long recordId, boolean favorited);

    /**
     * 删除未收藏的分析记录
     * @param username 用户名
     */
    void deleteUnfavoritedRecords(String username);

    /**
     * 获取用户收藏的分析记录
     * @param username 用户名
     * @return 收藏的分析记录列表
     */
    List<HealthAnalysisRecord> getFavoritedRecords(String username);
    
    /**
     * 删除单个分析记录
     * @param recordId 记录ID
     */
    void deleteRecord(Long recordId);

    /**
     * 批量删除分析记录
     * @param ids 记录ID列表
     */
    void batchDeleteRecords(List<Long> ids);

    /**
     * 更新分析记录
     * @param recordId 记录ID
     * @param record 更新数据
     * @return 更新后的记录
     */
    HealthAnalysisRecord updateRecord(Long recordId, Map<String, Object> record);
    
    /**
     * 按健康等级获取分析记录
     * @param username 用户名
     * @param healthLevel 健康等级
     * @return 分析记录列表
     */
    List<HealthAnalysisRecord> getAnalysisByHealthLevel(String username, String healthLevel);
}