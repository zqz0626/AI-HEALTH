package com.aihealth.repository;

import com.aihealth.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUsernameOrderByCreatedAtDesc(String username);

    int countByUsernameAndIsReadFalse(String username);

    List<Notification> findTop20ByUsernameOrderByCreatedAtDesc(String username);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true, n.locked = false WHERE n.id = :id AND n.isRead = false")
    int markAsRead(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true, n.locked = false WHERE n.username = :username AND n.isRead = false")
    int markAllAsRead(@Param("username") String username);

    @Modifying
    @Transactional
    @Query("DELETE FROM Notification n WHERE n.id = :id AND n.username = :username")
    int deleteByIdAndUsername(@Param("id") Long id, @Param("username") String username);

    @Modifying
    @Transactional
    @Query("DELETE FROM Notification n WHERE n.username = :username")
    int deleteAllByUsername(@Param("username") String username);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.locked = :locked WHERE n.id = :id AND n.username = :username")
    int setLocked(@Param("id") Long id, @Param("username") String username, @Param("locked") boolean locked);

    @Modifying
    @Transactional
    @Query("DELETE FROM Notification n WHERE n.username = :username AND n.locked = false")
    int deleteAllUnlockedByUsername(@Param("username") String username);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.username = :username AND n.locked = true")
    long countLockedByUsername(@Param("username") String username);
}
