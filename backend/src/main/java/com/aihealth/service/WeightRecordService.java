package com.aihealth.service;

import com.aihealth.entity.WeightRecord;
import java.util.List;

public interface WeightRecordService {
    WeightRecord saveWeightRecord(WeightRecord weightRecord);
    List<WeightRecord> getWeightRecordsByUsername(String username);
    List<WeightRecord> getWeightRecordsByUsernameAndDateRange(String username, String startDate, String endDate);
    void deleteWeightRecord(Long id);
    WeightRecord getWeightRecordById(Long id);
    void batchDeleteWeightRecords(List<Long> ids);
}