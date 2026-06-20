package com.aihealth.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "mood_photos")
public class MoodPhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "mood_record_id", nullable = false)
    private MoodRecord moodRecord;
    
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] photoData;
    
    private String filename;
    private String contentType;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MoodRecord getMoodRecord() {
        return moodRecord;
    }

    public void setMoodRecord(MoodRecord moodRecord) {
        this.moodRecord = moodRecord;
    }

    public byte[] getPhotoData() {
        return photoData;
    }

    public void setPhotoData(byte[] photoData) {
        this.photoData = photoData;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
