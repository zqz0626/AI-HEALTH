package com.aihealth.repository;

import com.aihealth.entity.SleepRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SleepRecordRepository extends JpaRepository<SleepRecord, Long> {
    List<SleepRecord> findByUsername(String username);
    @org.springframework.data.jpa.repository.Query("SELECT s FROM SleepRecord s WHERE s.username = :username AND s.sleepTime >= :startDate AND s.sleepTime < :endDate")
    List<SleepRecord> findByUsernameAndSleepTimeMonth(@org.springframework.data.repository.query.Param("username") String username, @org.springframework.data.repository.query.Param("startDate") LocalDateTime startDate, @org.springframework.data.repository.query.Param("endDate") LocalDateTime endDate);
    List<SleepRecord> findByUsernameAndSleepTimeBetween(String username, LocalDateTime startDate, LocalDateTime endDate);

    @Transactional
    void deleteByUsername(String username);
}