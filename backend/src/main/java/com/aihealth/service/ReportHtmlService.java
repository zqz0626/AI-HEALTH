package com.aihealth.service;

public interface ReportHtmlService {

    /**
     * 生成HTML格式的健康报告
     * @param username 用户名
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param reportType 报告类型（日报/周报/月报）
     * @return HTML字符串
     */
    String generateHtmlReport(String username, String startDate, String endDate, String reportType);
}
