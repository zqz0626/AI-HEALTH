package com.aihealth.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Column;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(indexes = {
    @Index(name = "idx_user_username", columnList = "username")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password;
    private String email;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private UserAvatar avatar;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<UserPhoto> photos;
    private String title;
    private String gender;
    private Double height;
    private Double weight;
    private Double bodyFatPercentage;
    private String lifestyle;
    private String city;
    private String birthDate;
    private String bio;
    private String phoneNumber;
    private String qq;
    private String goal;
    private String analysisNotes;
    private String registrationDate;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String filterPreferences;
    
    // 密保问题相关字段
    private String securityQuestion;  // 密保问题
    private String securityAnswer;    // 密保答案（加密存储）

    // AI助手设置字段
    private String aiAssistantName;      // AI助手名称
    private String aiAssistantAvatarType; // AI助手头像类型（icon/custom）
    private String aiAssistantPersonality; // AI助手性格/形态

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private AiAssistantAvatar aiAssistantAvatar;  // AI助手自定义头像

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserAvatar getAvatar() {
        return avatar;
    }

    public void setAvatar(UserAvatar avatar) {
        this.avatar = avatar;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getBodyFatPercentage() {
        return bodyFatPercentage;
    }

    public void setBodyFatPercentage(Double bodyFatPercentage) {
        this.bodyFatPercentage = bodyFatPercentage;
    }

    public String getLifestyle() {
        return lifestyle;
    }

    public void setLifestyle(String lifestyle) {
        this.lifestyle = lifestyle;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getQq() {
        return qq;
    }

    public void setQq(String qq) {
        this.qq = qq;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public String getAnalysisNotes() {
        return analysisNotes;
    }

    public void setAnalysisNotes(String analysisNotes) {
        this.analysisNotes = analysisNotes;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getFilterPreferences() {
        return filterPreferences;
    }

    public void setFilterPreferences(String filterPreferences) {
        this.filterPreferences = filterPreferences;
    }
    
    public List<UserPhoto> getPhotos() {
        return photos;
    }
    
    public void setPhotos(List<UserPhoto> photos) {
        this.photos = photos;
    }
    
    public String getSecurityQuestion() {
        return securityQuestion;
    }
    
    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }
    
    public String getSecurityAnswer() {
        return securityAnswer;
    }
    
    public void setSecurityAnswer(String securityAnswer) {
        this.securityAnswer = securityAnswer;
    }

    public String getAiAssistantName() {
        return aiAssistantName;
    }

    public void setAiAssistantName(String aiAssistantName) {
        this.aiAssistantName = aiAssistantName;
    }

    public String getAiAssistantAvatarType() {
        return aiAssistantAvatarType;
    }

    public void setAiAssistantAvatarType(String aiAssistantAvatarType) {
        this.aiAssistantAvatarType = aiAssistantAvatarType;
    }

    public AiAssistantAvatar getAiAssistantAvatar() {
        return aiAssistantAvatar;
    }

    public void setAiAssistantAvatar(AiAssistantAvatar aiAssistantAvatar) {
        this.aiAssistantAvatar = aiAssistantAvatar;
    }

    public String getAiAssistantPersonality() {
        return aiAssistantPersonality;
    }

    public void setAiAssistantPersonality(String aiAssistantPersonality) {
        this.aiAssistantPersonality = aiAssistantPersonality;
    }
}