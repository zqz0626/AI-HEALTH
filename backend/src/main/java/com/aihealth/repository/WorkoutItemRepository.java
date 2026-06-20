package com.aihealth.repository;

import com.aihealth.entity.WorkoutItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutItemRepository extends JpaRepository<WorkoutItem, Long> {
}