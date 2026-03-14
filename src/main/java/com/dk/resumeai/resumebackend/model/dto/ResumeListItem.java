package com.dk.resumeai.resumebackend.model.dto;

import com.dk.resumeai.resumebackend.model.entity.Resume;

import java.time.LocalDateTime;

/**
 * Lightweight response returned by {@code GET /api/resumes} (list endpoint).
 * <p>
 * Intentionally omits heavy fields like {@code extractedText} and detailed
 * score breakdowns (missing skills, feedback lists, etc.) that are only needed
 * on the detail view. Use {@link ResumeResponse} for the full detail.
 *
 * <pre>
 * {
 *   "resumeId": 42,
 *   "fileName": "john_doe_resume.pdf",
 *   "fileType": "pdf",
 *   "uploadedAt": "2025-06-01T10:30:00",
 *   "blobUrl": "https://...",
 *   "previewUrl": "https://...",
 *   "score": {
 *     "overallScore": 78,
 *     "atsScore": 82,
 *     "skillScore": 75,
 *     "experienceScore": 70,
 *     "professionalismScore": 85.5,
 *     "confidence": 90.0,
 *     "interpretation": "High confidence – Good match",
 *     "detectedIndustry": "Software Engineering",
 *     "industryScore": 88.0
 *   }
 * }
 * </pre>
 *
 * @see ResumeResponse for the full detail response shape.
 */
public class ResumeListItem {

    private Long resumeId;
    private String fileName;
    /** Lowercase file extension, e.g. {@code "pdf"} or {@code "docx"}. */
    private String fileType;
    private LocalDateTime uploadedAt;
    /** Absolute Azure SAS URL valid for 1 year. */
    private String blobUrl;
    /**
     * URL suitable for in-browser preview.
     * For PDF files this equals {@code blobUrl}.
     * For DOCX files this is a Google Docs viewer URL wrapping {@code blobUrl}.
     */
    private String previewUrl;
    /** Compact score summary. Null when no job description was provided on upload. */
    private ScoreSummary score;

    public static ResumeListItem fromEntity(Resume resume) {
        ResumeListItem item = new ResumeListItem();
        item.resumeId = resume.getId();
        item.fileName = resume.getFileName();
        item.fileType = resolveFileType(resume.getFileName());
        item.uploadedAt = resume.getUploadedAt();
        item.blobUrl = resume.getBlobUrl();
        item.previewUrl = buildPreviewUrl(resume.getBlobUrl(), item.fileType);
        item.score = ScoreSummary.fromEntity(resume.getResumeScore());
        return item;
    }

    private static String resolveFileType(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "pdf";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    private static String buildPreviewUrl(String blobUrl, String fileType) {
        if (blobUrl == null) {
            return null;
        }
        if ("docx".equals(fileType) || "doc".equals(fileType)) {
            return "https://docs.google.com/viewer?url=" + blobUrl + "&embedded=true";
        }
        return blobUrl;
    }

    public Long getResumeId() { return resumeId; }
    public String getFileName() { return fileName; }
    public String getFileType() { return fileType; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public String getBlobUrl() { return blobUrl; }
    public String getPreviewUrl() { return previewUrl; }
    public ScoreSummary getScore() { return score; }
}
