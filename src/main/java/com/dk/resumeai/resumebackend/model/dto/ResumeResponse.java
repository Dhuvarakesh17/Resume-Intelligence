package com.dk.resumeai.resumebackend.model.dto;

import com.dk.resumeai.resumebackend.model.entity.Resume;

import java.time.LocalDateTime;

/**
 * Full detail response returned by {@code GET /api/resumes/{id}} and
 * {@code POST /api/resumes/upload}.
 * <p>
 * Includes all fields needed by ScoreDisplay: complete score breakdown,
 * extracted text, file metadata, and preview helpers.
 *
 * @see ResumeListItem for the lightweight list response shape.
 */
public class ResumeResponse {

    private Long resumeId;
    private String fileName;
    /** Lowercase file extension, e.g. {@code "pdf"} or {@code "docx"}. */
    private String fileType;
    /** Absolute Azure SAS URL valid for 1 year. */
    private String blobUrl;
    /**
     * URL suitable for in-browser preview.
     * For PDF files this equals {@code blobUrl}.
     * For DOCX files this is a Google Docs viewer URL wrapping {@code blobUrl}.
     */
    private String previewUrl;
    /** Raw extracted text (up to 10 000 characters). */
    private String extractedText;
    /** Alias for {@code extractedText} — kept for frontend compatibility. */
    private String resumeText;
    private LocalDateTime uploadedAt;
    /** Full score breakdown. Null when no job description was provided on upload. */
    private ResumeScoreResponse score;

    public static ResumeResponse fromEntity(Resume resume) {
        ResumeResponse response = new ResumeResponse();
        response.resumeId = resume.getId();
        response.fileName = resume.getFileName();
        response.fileType = resolveFileType(resume.getFileName());
        response.blobUrl = resume.getBlobUrl();
        response.previewUrl = buildPreviewUrl(resume.getBlobUrl(), response.fileType);
        response.extractedText = resume.getExtractedText();
        response.resumeText = resume.getExtractedText();
        response.uploadedAt = resume.getUploadedAt();
        response.score = ResumeScoreResponse.fromEntity(resume.getResumeScore());
        return response;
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

    public Long getResumeId() {
        return resumeId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public String getBlobUrl() {
        return blobUrl;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public String getResumeText() {
        return resumeText;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public ResumeScoreResponse getScore() {
        return score;
    }
}
