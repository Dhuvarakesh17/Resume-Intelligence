package com.dk.resumeai.resumebackend.model.dto;

import com.dk.resumeai.resumebackend.model.entity.ResumeScore;

/**
 * Compact score summary returned in list responses ({@code GET /api/resumes}).
 * Contains only the key metric scores needed for dashboard/list views.
 * <p>
 * All score fields are normalised to the <strong>0–100</strong> integer range
 * (except {@code professionalismScore} which is a Double 0–100).
 *
 * @see ResumeScoreResponse for the full score object returned by the detail endpoint.
 */
public class ScoreSummary {

    private Integer overallScore;
    private Integer atsScore;
    private Integer skillScore;
    private Integer experienceScore;
    /** 0.0 – 100.0. Null when word-quality analysis was not run. */
    private Double professionalismScore;

    // ── v2.0 fields (null when enhanced analysis was not run) ─────────────────
    private Double confidence;
    private String interpretation;
    private String detectedIndustry;
    private Double industryScore;

    public static ScoreSummary fromEntity(ResumeScore score) {
        if (score == null) {
            return null;
        }
        ScoreSummary s = new ScoreSummary();
        s.overallScore = score.getOverallScore();
        s.atsScore = score.getAtsScore();
        s.skillScore = score.getSkillScore();
        s.experienceScore = score.getExperienceScore();
        s.professionalismScore = score.getProfessionalismScore();
        s.confidence = score.getConfidence();
        s.interpretation = score.getInterpretation();
        s.detectedIndustry = score.getDetectedIndustry();
        s.industryScore = score.getIndustryScore();
        return s;
    }

    public Integer getOverallScore() { return overallScore; }
    public Integer getAtsScore() { return atsScore; }
    public Integer getSkillScore() { return skillScore; }
    public Integer getExperienceScore() { return experienceScore; }
    public Double getProfessionalismScore() { return professionalismScore; }
    public Double getConfidence() { return confidence; }
    public String getInterpretation() { return interpretation; }
    public String getDetectedIndustry() { return detectedIndustry; }
    public Double getIndustryScore() { return industryScore; }
}
