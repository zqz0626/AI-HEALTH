package com.aihealth.scheduler;

import com.aihealth.entity.User;
import com.aihealth.repository.UserRepository;
import com.aihealth.service.AiHealthAnalysisService;
import com.aihealth.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

@Component
public class ReportScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ReportScheduler.class);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'00:00");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AiHealthAnalysisService aiHealthAnalysisService;

    @Autowired
    private NotificationService notificationService;

    /**
     * 每日 9:50 推送前一天的日报
     */
    @Scheduled(cron = "0 50 9 * * *")
    public void generateDailyReports() {
        logger.info("===== 定时任务：每日健康日报开始 =====");
        LocalDate yesterday = LocalDate.now().minusDays(1);
        String startDate = yesterday.format(FORMAT);
        String endDate = yesterday.format(FORMAT);
        generateReportsForAllUsers(startDate, endDate, "日报", "daily");
        logger.info("===== 定时任务：每日健康日报结束 =====");
    }

    /**
     * 每周一 10:00 推送上一周的周报
     */
    @Scheduled(cron = "0 0 10 * * MON")
    public void generateWeeklyReports() {
        logger.info("===== 定时任务：每周健康周报开始 =====");
        LocalDate today = LocalDate.now();
        LocalDate lastMonday = today.minusWeeks(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate lastSunday = lastMonday.plusDays(6);

        String startDate = lastMonday.format(FORMAT);
        String endDate = lastSunday.format(FORMAT);
        generateReportsForAllUsers(startDate, endDate, "周报", "weekly");
        logger.info("===== 定时任务：每周健康周报结束 =====");
    }

    /**
     * 每月1日 10:00 推送上一月的月报
     */
    @Scheduled(cron = "0 0 10 1 * *")
    public void generateMonthlyReports() {
        logger.info("===== 定时任务：每月健康月报开始 =====");
        LocalDate firstOfCurrentMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate lastDayOfLastMonth = firstOfCurrentMonth.minusDays(1);
        LocalDate firstOfLastMonth = lastDayOfLastMonth.withDayOfMonth(1);

        String startDate = firstOfLastMonth.format(FORMAT);
        String endDate = lastDayOfLastMonth.format(FORMAT);
        generateReportsForAllUsers(startDate, endDate, "月报", "monthly");
        logger.info("===== 定时任务：每月健康月报结束 =====");
    }

    /**
     * 为所有用户生成报告
     */
    private void generateReportsForAllUsers(String startDate, String endDate, String reportType, String typeKey) {
        List<User> users = userRepository.findAll();

        if (users == null || users.isEmpty()) {
            logger.warn("没有注册用户，跳过{}生成", reportType);
            return;
        }

        int successCount = 0;
        int failCount = 0;

        for (User user : users) {
            String username = user.getUsername();
            if (username == null || username.trim().isEmpty()) {
                continue;
            }

            try {
                logger.debug("为用户 {} 生成{}: {} ~ {}", username, reportType, startDate, endDate);
                Map<String, Object> result = aiHealthAnalysisService.generateHealthAnalysis(username, startDate, endDate);

                if (result != null && result.containsKey("analysis")) {
                    // 保存分析记录
                    Long reportId = aiHealthAnalysisService.saveAnalysisRecord(username, startDate, endDate, result);
                    successCount++;
                    logger.info("{} 生成成功 - 用户: {}, 健康等级: {}",
                            reportType, username, result.getOrDefault("healthLevel", "未评价"));

                    // 创建通知
                    try {
                        String assistantName = (user.getAiAssistantName() != null && !user.getAiAssistantName().trim().isEmpty())
                                ? user.getAiAssistantName().trim() : "AI小助手";
                        String healthLevel = result.getOrDefault("healthLevel", "未评价").toString();
                        String notificationTitle = assistantName + " · " + reportType + "已生成";
                        String notificationContent = String.format(
                                "你的%s健康报告（%s ~ %s）已生成完毕，综合评价为【%s】。" +
                                "报告基于你近期的饮食、运动、睡眠、情绪和体重数据生成，" +
                                "包含了详细的健康评价、个性化建议和改进方向。" +
                                "点击通知可以查看完整报告详情。",
                                reportType, startDate, endDate, healthLevel);
                        notificationService.createNotification(username, notificationTitle, notificationContent, typeKey, reportId);
                    } catch (Exception e) {
                        logger.warn("创建通知失败 - 用户: {}, 错误: {}", username, e.getMessage());
                    }
                } else {
                    failCount++;
                    logger.warn("{} 生成失败 - 用户: {}, 无分析内容", reportType, username);
                }
            } catch (Exception e) {
                failCount++;
                logger.error("{} 生成异常 - 用户: {}, 错误: {}", reportType, username, e.getMessage());
            }
        }

        logger.info("{} 生成完毕 - 成功: {}, 失败: {}, 总用户: {}",
                reportType, successCount, failCount, users.size());
    }
}
