package com.aihealth.service;

import com.aihealth.entity.MoodRecord;

import java.util.List;

public interface MoodRecordService {
    MoodRecord addMoodRecord(MoodRecord moodRecord);
    MoodRecord updateMoodRecord(MoodRecord moodRecord);
    MoodRecord saveMoodRecord(MoodRecord moodRecord);
    MoodRecord getMoodRecordById(Long id);
    List<MoodRecord> getMoodRecordsByUsername(String username);
    List<MoodRecord> getMoodRecordsByUsernameAndDate(String username, String date);
    List<MoodRecord> getMoodRecordsByUsernameAndDateRange(String username, String startDate, String endDate);
    void deleteMoodRecord(Long id);
    void deleteAllMoodRecords();
    void batchDeleteMoodRecords(List<Long> ids);
}