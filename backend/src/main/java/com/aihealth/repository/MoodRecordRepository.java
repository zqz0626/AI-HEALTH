package com.aihealth.repository;

import com.aihealth.entity.MoodRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface MoodRecordRepository extends JpaRepository<MoodRecord, Long> {
    List<MoodRecord> findByUsername(String username);
    List<MoodRecord> findByUsernameAndRecordTimeBetween(String username, LocalDateTime startDateTime, LocalDateTime endDateTime);
    
    @Query("SELECT m FROM MoodRecord m WHERE m.username = :username AND m.recordTime >= :startDateTime AND m.recordTime <= :endDateTime")
    List<MoodRecord> findByUsernameAndDateRange(@Param("username") String username, @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);

    @Transactional
    void deleteByUsername(String username);
}