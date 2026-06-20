package com.aihealth.controller;

import com.aihealth.service.WeightRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/weight/summary")
@ComponentScan(basePackages = {"controller", "service"})
public class WeightRecordSummaryController {

    private static final Logger logger = LoggerFactory.getLogger(WeightRecordSummaryController.class);

    @Autowired
    private WeightRecordSummaryService weightRecordSummaryService;

    @GetMapping
    public Map<String, Object> getWeightRecordSummary(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        logger.info("Received request for weight record summary: username={}, startDate={}, endDate={}", username, startDate, endDate);
        try {
            Map<String, Object> result = weightRecordSummaryService.getWeightRecordSummary(username, startDate, endDate);
            logger.info("Successfully returned weight record summary: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error processing weight record summary request", e);
            throw new RuntimeException("处理体重记录总结时出错: " + e.getMessage(), e);
        }
    }
}
