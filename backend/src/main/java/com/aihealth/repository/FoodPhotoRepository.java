package com.aihealth.repository;

import com.aihealth.entity.FoodPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodPhotoRepository extends JpaRepository<FoodPhoto, Long> {
}