package com.aihealth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "weight_records", indexes = {
    @Index(name = "idx_weight_record_username", columnList = "username"),
    @Index(name = "idx_weight_record_user_id", columnList = "user_id"),
    @Index(name = "idx_weight_record_record_date", columnList = "record_date")
})
public class WeightRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "username", nullable = false)
    private String username;
    
    @Column(name = "weight", nullable = false)
    private double weight;
    
    @Column(name = "record_date", nullable = false)
    private LocalDateTime recordDate;
    
    @Column(name = "notes")
    private String notes;
    
    @Column(name = "favorited", nullable = false, columnDefinition = "boolean default false")
    private boolean favorited = false;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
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
    
    public double getWeight() {
        return weight;
    }
    
    public void setWeight(double weight) {
        this.weight = weight;
    }
    
    public LocalDateTime getRecordDate() {
        return recordDate;
    }
    
    public void setRecordDate(LocalDateTime recordDate) {
        this.recordDate = recordDate;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public boolean isFavorited() {
        return favorited;
    }
    
    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
}