package com.aihealth.repository;

import com.aihealth.entity.MoodPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MoodPhotoRepository extends JpaRepository<MoodPhoto, Long> {
}