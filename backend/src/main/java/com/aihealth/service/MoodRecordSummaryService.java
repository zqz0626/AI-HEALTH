package com.aihealth.service;

import java.util.Map;

public interface MoodRecordSummaryService {
    Map<String, Object> getMoodRecordSummary(String username, String startDate, String endDate);
}
