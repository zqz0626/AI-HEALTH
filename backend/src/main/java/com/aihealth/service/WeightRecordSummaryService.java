package com.aihealth.service;

import java.util.Map;

public interface WeightRecordSummaryService {
    Map<String, Object> getWeightRecordSummary(String username, String startDate, String endDate);
}
