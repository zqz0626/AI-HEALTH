package com.aihealth.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(indexes = {
    @Index(name = "idx_food_record_username", columnList = "username"),
    @Index(name = "idx_food_record_record_time", columnList = "recordTime")
})
public class FoodRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String mealType;
    private LocalDateTime recordTime;
    private String calories;
    private Double totalCarbs;    // 碳水化合物(g)
    private Double totalProtein;  // 蛋白质(g)
    private Double totalFat;      // 脂肪(g)
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(columnDefinition = "TEXT")
    private String screenshotData; // AI从食物照片提取的原始JSON数据
    private boolean favorited = false;
    
    @OneToMany(mappedBy = "foodRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FoodItem> foodItems;
    
    @OneToMany(mappedBy = "foodRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FoodPhoto> photos;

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

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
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

    public String getScreenshotData() {
        return screenshotData;
    }

    public void setScreenshotData(String screenshotData) {
        this.screenshotData = screenshotData;
    }

    public String getCalories() {
        return calories;
    }

    public void setCalories(String calories) {
        this.calories = calories;
    }

    public Double getTotalCarbs() {
        return totalCarbs;
    }

    public void setTotalCarbs(Double totalCarbs) {
        this.totalCarbs = totalCarbs;
    }

    public Double getTotalProtein() {
        return totalProtein;
    }

    public void setTotalProtein(Double totalProtein) {
        this.totalProtein = totalProtein;
    }

    public Double getTotalFat() {
        return totalFat;
    }

    public void setTotalFat(Double totalFat) {
        this.totalFat = totalFat;
    }

    public List<FoodPhoto> getPhotos() {
        return photos;
    }

    public void setPhotos(List<FoodPhoto> photos) {
        this.photos = photos;
    }

    public List<FoodItem> getFoodItems() {
        return foodItems;
    }

    public void setFoodItems(List<FoodItem> foodItems) {
        this.foodItems = foodItems;
    }

    public boolean isFavorited() {
        return favorited;
    }

    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }
}
