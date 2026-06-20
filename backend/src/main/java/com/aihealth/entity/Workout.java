package com.aihealth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(indexes = {
    @Index(name = "idx_workout_username", columnList = "username"),
    @Index(name = "idx_workout_record_time", columnList = "recordTime")
})
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String recordName;
    private LocalDateTime recordTime;
    private String caloriesBurned;
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(columnDefinition = "TEXT")
    private String screenshotData; // AI从截图提取的原始JSON数据
    private boolean favorited = false;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_id")
    private List<WorkoutItem> exerciseItems;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_id")
    private List<WorkoutPhoto> photos;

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

    public String getRecordName() {
        return recordName;
    }

    public void setRecordName(String recordName) {
        this.recordName = recordName;
    }

    public LocalDateTime getRecordTime() {
        return recordTime;
    }

    public void setRecordTime(LocalDateTime recordTime) {
        this.recordTime = recordTime;
    }

    public String getCaloriesBurned() {
        return caloriesBurned;
    }

    public void setCaloriesBurned(String caloriesBurned) {
        this.caloriesBurned = caloriesBurned;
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

    public List<WorkoutItem> getExerciseItems() {
        return exerciseItems;
    }

    public void setExerciseItems(List<WorkoutItem> exerciseItems) {
        this.exerciseItems = exerciseItems;
    }

    public List<WorkoutPhoto> getPhotos() {
        return photos;
    }

    public void setPhotos(List<WorkoutPhoto> photos) {
        this.photos = photos;
    }

    public boolean isFavorited() {
        return favorited;
    }

    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }
}
