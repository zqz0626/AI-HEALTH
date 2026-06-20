package com.aihealth.service;

import java.util.Map;

public interface WorkoutSummaryService {
    Map<String, Object> getWorkoutSummary(String username, String startDate, String endDate);
}
