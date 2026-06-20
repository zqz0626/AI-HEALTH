package com.aihealth.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "sleep_photos")
public class SleepPhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "sleep_record_id")
    private SleepRecord sleepRecord;
    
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
    
    public SleepRecord getSleepRecord() {
        return sleepRecord;
    }
    
    public void setSleepRecord(SleepRecord sleepRecord) {
        this.sleepRecord = sleepRecord;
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
