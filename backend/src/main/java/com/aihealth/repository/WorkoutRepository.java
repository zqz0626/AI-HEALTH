package com.aihealth.repository;

import com.aihealth.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT w FROM Workout w WHERE w.username = :username AND w.recordTime >= :startDate AND w.recordTime < :endDate")
    List<Workout> findByUsernameAndRecordDatePrefix(@org.springframework.data.repository.query.Param("username") String username, @org.springframework.data.repository.query.Param("startDate") LocalDateTime startDate, @org.springframework.data.repository.query.Param("endDate") LocalDateTime endDate);
    List<Workout> findByUsername(String username);
    List<Workout> findByUsernameAndRecordTimeBetween(String username, LocalDateTime startDate, LocalDateTime endDate);

    @Transactional
    void deleteByUsername(String username);
}