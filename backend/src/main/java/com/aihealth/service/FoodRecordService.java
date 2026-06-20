package com.aihealth.service;

import com.aihealth.entity.FoodRecord;
import java.util.List;

public interface FoodRecordService {
    FoodRecord addFoodRecord(FoodRecord foodRecord);
    FoodRecord addFoodRecord(FoodRecord foodRecord, boolean enableAi);
    FoodRecord updateFoodRecord(FoodRecord foodRecord);
    FoodRecord updateFoodRecord(FoodRecord foodRecord, boolean enableAi);
    FoodRecord saveFoodRecord(FoodRecord foodRecord);
    FoodRecord getFoodRecordById(Long id);
    List<FoodRecord> getFoodRecordsByUsername(String username);
    List<FoodRecord> getFoodRecordsByUsernameAndDate(String username, String date);
    List<FoodRecord> getFoodRecordsByUsernameAndDateRange(String username, String startDate, String endDate);
    void deleteFoodRecord(Long id);
    void deleteAllFoodRecords();
    void batchDeleteFoodRecords(List<Long> ids);
}