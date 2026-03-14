package com.dk.resumeai.resumebackend.model.dto;

import com.dk.resumeai.resumebackend.model.entity.User;

import java.time.LocalDateTime;

public class UserProfileResponse {

    // ── Identity ───────────────────────────────────────────────────────────────
    private Long userId;
    private String email;
    private String name;
    private String role;

    // ── Profile ────────────────────────────────────────────────────────────────
    private String phone;
    private String location;
    private String bio;
    private String avatarUrl;
    private String linkedinUrl;
    private String githubUrl;
    private String websiteUrl;

    // ── Timestamps ─────────────────────────────────────────────────────────────
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ── Dashboard Stats ────────────────────────────────────────────────────────
    private int totalResumes;
    private Integer bestScore;
    private Double averageScore;
    private LocalDateTime lastUploadedAt;

    // ── Factory ────────────────────────────────────────────────────────────────

    public static UserProfileResponse fromEntity(User user) {
        UserProfileResponse r = new UserProfileResponse();
        r.userId = user.getId();
        r.email = user.getEmail();
        r.name = user.getName();
        r.role = user.getRole();
        r.phone = user.getPhone();
        r.location = user.getLocation();
        r.bio = user.getBio();
        r.avatarUrl = user.getAvatarUrl();
        r.linkedinUrl = user.getLinkedinUrl();
        r.githubUrl = user.getGithubUrl();
        r.websiteUrl = user.getWebsiteUrl();
        r.createdAt = user.getCreatedAt();
        r.updatedAt = user.getUpdatedAt();
        return r;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public String getLocation() { return location; }
    public String getBio() { return bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getGithubUrl() { return githubUrl; }
    public String getWebsiteUrl() { return websiteUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public int getTotalResumes() { return totalResumes; }
    public void setTotalResumes(int totalResumes) { this.totalResumes = totalResumes; }

    public Integer getBestScore() { return bestScore; }
    public void setBestScore(Integer bestScore) { this.bestScore = bestScore; }

    public Double getAverageScore() { return averageScore; }
    public void setAverageScore(Double averageScore) { this.averageScore = averageScore; }

    public LocalDateTime getLastUploadedAt() { return lastUploadedAt; }
    public void setLastUploadedAt(LocalDateTime lastUploadedAt) { this.lastUploadedAt = lastUploadedAt; }
}
