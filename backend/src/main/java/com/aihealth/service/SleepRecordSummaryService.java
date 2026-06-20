package com.aihealth.service;

import java.util.Map;

public interface SleepRecordSummaryService {
    Map<String, Object> getSleepRecordSummary(String username, String startDate, String endDate);
}
