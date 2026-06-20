package com.aihealth.controller;

import com.aihealth.service.SleepRecordSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/sleep-record/summary")
@ComponentScan(basePackages = {"controller", "service"})
public class SleepRecordSummaryController {

    private static final Logger logger = LoggerFactory.getLogger(SleepRecordSummaryController.class);

    @Autowired
    private SleepRecordSummaryService sleepRecordSummaryService;

    @GetMapping
    public Map<String, Object> getSleepRecordSummary(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        logger.info("Received request for sleep record summary: username={}, startDate={}, endDate={}", username, startDate, endDate);
        try {
            Map<String, Object> result = sleepRecordSummaryService.getSleepRecordSummary(username, startDate, endDate);
            logger.info("Successfully returned sleep record summary: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error processing sleep record summary request", e);
            throw e;
        }
    }
}
