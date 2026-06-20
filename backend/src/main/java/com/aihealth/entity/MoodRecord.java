package com.aihealth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "mood_records", indexes = {
    @Index(name = "idx_mood_record_username", columnList = "username"),
    @Index(name = "idx_mood_record_user_id", columnList = "user_id"),
    @Index(name = "idx_mood_record_record_time", columnList = "record_time")
})
public class MoodRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "username", nullable = false)
    private String username;
    
    @Column(name = "user_id", nullable = false, columnDefinition = "BIGINT DEFAULT 0")
    private Long userId;
    
    @Column(nullable = false)
    private String mood;
    
    @Column(name = "record_time", nullable = false)
    private LocalDateTime recordTime;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @OneToMany(mappedBy = "moodRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MoodPhoto> photos;
    
    @Column(name = "favorited", nullable = false, columnDefinition = "BOOLEAN DEFAULT false")
    private boolean favorited;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public LocalDateTime getRecordTime() {
        return recordTime;
    }

    public void setRecordTime(LocalDateTime recordTime) {
        this.recordTime = recordTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<MoodPhoto> getPhotos() {
        return photos;
    }

    public void setPhotos(List<MoodPhoto> photos) {
        this.photos = photos;
    }

    public boolean isFavorited() {
        return favorited;
    }

    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }
}
