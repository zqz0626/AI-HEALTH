package com.aihealth.repository;

import com.aihealth.entity.WeightRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

public interface WeightRecordRepository extends JpaRepository<WeightRecord, Long> {
    List<WeightRecord> findByUsernameOrderByRecordDateDesc(String username);
    
    @Query("SELECT w FROM WeightRecord w WHERE w.username = :username AND w.recordDate >= :startDate AND w.recordDate <= :endDate")
    List<WeightRecord> findByUsernameAndDateRange(@Param("username") String username, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Transactional
    void deleteByUsername(String username);
}