package com.aihealth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "sleep_records", indexes = {
    @Index(name = "idx_sleep_record_username", columnList = "username")
})
public class SleepRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String recordName;
    private LocalDateTime sleepTime;
    private LocalDateTime wakeTime;
    private String duration;
    private String sleepQuality;
    @Column(columnDefinition = "LONGTEXT")
    private String notes;
    @Column(columnDefinition = "TEXT")
    private String screenshotData; // AI从截图提取的原始JSON数据
    private String username;
    private boolean favorited = false;
    
    @OneToMany(mappedBy = "sleepRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SleepPhoto> photos;
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getRecordName() {
        return recordName;
    }
    
    public void setRecordName(String recordName) {
        this.recordName = recordName;
    }
    
    public LocalDateTime getSleepTime() {
        return sleepTime;
    }
    
    public void setSleepTime(LocalDateTime sleepTime) {
        this.sleepTime = sleepTime;
    }
    
    public LocalDateTime getWakeTime() {
        return wakeTime;
    }
    
    public void setWakeTime(LocalDateTime wakeTime) {
        this.wakeTime = wakeTime;
    }
    
    public String getDuration() {
        return duration;
    }
    
    public void setDuration(String duration) {
        this.duration = duration;
    }
    
    public String getSleepQuality() {
        return sleepQuality;
    }
    
    public void setSleepQuality(String sleepQuality) {
        this.sleepQuality = sleepQuality;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public String getScreenshotData() {
        return screenshotData;
    }
    
    public void setScreenshotData(String screenshotData) {
        this.screenshotData = screenshotData;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public boolean isFavorited() {
        return favorited;
    }
    
    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }
    
    public List<SleepPhoto> getPhotos() {
        return photos;
    }
    
    public void setPhotos(List<SleepPhoto> photos) {
        this.photos = photos;
    }
}
