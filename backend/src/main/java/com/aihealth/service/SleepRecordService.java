package com.aihealth.service;

import com.aihealth.entity.SleepRecord;
import java.util.List;

public interface SleepRecordService {
    List<SleepRecord> getSleepRecordsByUsername(String username);
    List<SleepRecord> getSleepRecordsByUsernameAndMonth(String username, int year, int month);
    List<SleepRecord> getSleepRecordsByUsernameAndDateRange(String username, String startDate, String endDate);
    SleepRecord addSleepRecord(SleepRecord sleepRecord);
    SleepRecord addSleepRecord(SleepRecord sleepRecord, boolean enableAi);
    SleepRecord updateSleepRecord(SleepRecord sleepRecord);
    SleepRecord updateSleepRecord(SleepRecord sleepRecord, boolean enableAi);
    void deleteSleepRecord(Long id);
    void batchDeleteSleepRecords(List<Long> ids);
    SleepRecord getSleepRecordById(Long id);
}