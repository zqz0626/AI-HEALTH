package com.aihealth.repository;

import com.aihealth.entity.WorkoutPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutPhotoRepository extends JpaRepository<WorkoutPhoto, Long> {
}