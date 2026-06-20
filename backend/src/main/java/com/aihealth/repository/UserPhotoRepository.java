package com.aihealth.repository;

import com.aihealth.entity.UserPhoto;
import com.aihealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface UserPhotoRepository extends JpaRepository<UserPhoto, Long> {
    List<UserPhoto> findByUser(User user);

    @Transactional
    void deleteByUser(User user);
}