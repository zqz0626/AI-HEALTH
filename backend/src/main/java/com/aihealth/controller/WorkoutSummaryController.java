package com.aihealth.controller;

import com.aihealth.service.WorkoutSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.ComponentScan;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/workout/summary")
@ComponentScan(basePackages = {"controller", "service"})
public class WorkoutSummaryController {

    private static final Logger logger = LoggerFactory.getLogger(WorkoutSummaryController.class);

    @Autowired
    private WorkoutSummaryService workoutSummaryService;

    @GetMapping
    public Map<String, Object> getWorkoutSummary(
            @RequestParam("username") String username,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        logger.info("Received request for workout summary: username={}, startDate={}, endDate={}", username, startDate, endDate);
        try {
            Map<String, Object> result = workoutSummaryService.getWorkoutSummary(username, startDate, endDate);
            logger.info("Successfully returned workout summary: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error processing workout summary request", e);
            throw e;
        }
    }
}
