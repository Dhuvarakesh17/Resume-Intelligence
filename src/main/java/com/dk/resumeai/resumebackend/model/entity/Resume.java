package com.dk.resumeai.resumebackend.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resumes")
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 Many resumes belong to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "blob_url", nullable = false, columnDefinition = "TEXT")
    private String blobUrl;

    @Column(name = "extracted_text", columnDefinition = "TEXT")
    private String extractedText;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    // 🔗 One resume has exactly one score
    @OneToOne(mappedBy = "resume", cascade = CascadeType.ALL,fetch=FetchType.LAZY)
    private ResumeScore resumeScore;

    // ---------------- AUTO TIMESTAMP ----------------
    @PrePersist
    public void prePersist() {
        this.uploadedAt = LocalDateTime.now();
    }

    // Getters & setters
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getExtractedText(){return extractedText;}

    public void setExtractedText(String extractedText){ this.extractedText=extractedText;}

    public void setUser(User user) {
        this.user = user;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getBlobUrl() {
        return blobUrl;
    }

    public void setBlobUrl(String blobUrl) {
        this.blobUrl = blobUrl;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public ResumeScore getResumeScore() {
        return resumeScore;
    }

    public void setResumeScore(ResumeScore resumeScore) {
        this.resumeScore = resumeScore;
    }
}
