package com.aihealth.repository;

import com.aihealth.entity.AiChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiChatHistoryRepository extends JpaRepository<AiChatHistory, Long> {

    /**
     * 根据用户名查询所有对话历史，按创建时间倒序
     */
    List<AiChatHistory> findByUsernameOrderByCreatedAtDesc(String username);

    /**
     * 根据用户名和会话ID查询对话历史
     */
    Optional<AiChatHistory> findByUsernameAndSessionId(String username, String sessionId);

    /**
     * 根据用户名和会话ID删除对话历史
     */
    void deleteByUsernameAndSessionId(String username, String sessionId);

    /**
     * 根据用户名删除所有对话历史
     */
    void deleteByUsername(String username);

    /**
     * 统计用户的对话历史数量
     */
    long countByUsername(String username);
}
