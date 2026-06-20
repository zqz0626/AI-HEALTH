package com.aihealth.controller;

import com.aihealth.service.FoodRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/food-record/summary")
@ComponentScan(basePackages = {"controller", "service"})
public class FoodRecordSummaryController {

    private static final Logger logger = LoggerFactory.getLogger(FoodRecordSummaryController.class);

    @Autowired
    private FoodRecordSummaryService foodRecordSummaryService;

    @GetMapping
    public Map<String, Object> getFoodRecordSummary(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        logger.info("Received request for food record summary: username={}, startDate={}, endDate={}", username, startDate, endDate);
        try {
            Map<String, Object> result = foodRecordSummaryService.getFoodRecordSummary(username, startDate, endDate);
            logger.info("Successfully returned food record summary: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error processing food record summary request", e);
            throw new RuntimeException("处理饮食记录总结时出错: " + e.getMessage(), e);
        }
    }
}
