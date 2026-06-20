package com.aihealth.repository;

import com.aihealth.entity.AiAssistantAvatar;
import com.aihealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiAssistantAvatarRepository extends JpaRepository<AiAssistantAvatar, Long> {

    /**
     * 根据用户查找AI助手头像
     */
    Optional<AiAssistantAvatar> findByUser(User user);

    /**
     * 根据用户删除AI助手头像
     */
    void deleteByUser(User user);
}
