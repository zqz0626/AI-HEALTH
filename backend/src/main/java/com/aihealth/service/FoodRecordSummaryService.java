package com.aihealth.service;

import java.util.Map;

public interface FoodRecordSummaryService {
    Map<String, Object> getFoodRecordSummary(String username, String startDate, String endDate);
}
