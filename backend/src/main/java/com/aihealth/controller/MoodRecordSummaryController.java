package com.aihealth.controller;

import com.aihealth.service.MoodRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/mood/summary")
@ComponentScan(basePackages = {"controller", "service"})
public class MoodRecordSummaryController {

    private static final Logger logger = LoggerFactory.getLogger(MoodRecordSummaryController.class);

    @Autowired
    private MoodRecordSummaryService moodRecordSummaryService;

    @GetMapping
    public Map<String, Object> getMoodRecordSummary(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        logger.info("Received request for mood record summary: username={}, startDate={}, endDate={}", username, startDate, endDate);
        try {
            Map<String, Object> result = moodRecordSummaryService.getMoodRecordSummary(username, startDate, endDate);
            logger.info("Successfully returned mood record summary: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error processing mood record summary request", e);
            throw new RuntimeException("处理情绪记录总结时出错: " + e.getMessage(), e);
        }
    }
}
