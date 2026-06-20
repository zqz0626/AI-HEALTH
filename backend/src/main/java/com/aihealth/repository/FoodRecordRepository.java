package com.aihealth.repository;

import com.aihealth.entity.FoodRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

public interface FoodRecordRepository extends JpaRepository<FoodRecord, Long> {
    List<FoodRecord> findByUsername(String username);
    @org.springframework.data.jpa.repository.Query("SELECT f FROM FoodRecord f WHERE f.username = :username AND f.recordTime >= :startDate AND f.recordTime < :endDate")
    List<FoodRecord> findByUsernameAndRecordDatePrefix(@org.springframework.data.repository.query.Param("username") String username, @org.springframework.data.repository.query.Param("startDate") LocalDateTime startDate, @org.springframework.data.repository.query.Param("endDate") LocalDateTime endDate);
    List<FoodRecord> findByUsernameAndRecordTimeBetween(String username, LocalDateTime startDate, LocalDateTime endDate);

    @Transactional
    void deleteByUsername(String username);
}