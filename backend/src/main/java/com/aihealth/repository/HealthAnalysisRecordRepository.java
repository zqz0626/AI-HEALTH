package com.aihealth.repository;

import com.aihealth.entity.HealthAnalysisRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthAnalysisRecordRepository extends JpaRepository<HealthAnalysisRecord, Long> {

    List<HealthAnalysisRecord> findByUsernameOrderByCreatedAtDesc(String username);

    List<HealthAnalysisRecord> findByUsernameAndStartDateAndEndDate(String username, String startDate, String endDate);

    List<HealthAnalysisRecord> findByUsernameAndFavoritedTrueOrderByCreatedAtDesc(String username);

    List<HealthAnalysisRecord> findByUsernameAndHealthLevelOrderByCreatedAtDesc(String username, String healthLevel);

    void deleteByUsernameAndFavoritedFalse(String username);

    void deleteByUsername(String username);
}