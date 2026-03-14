package com.dk.resumeai.resumebackend.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_scores")
public class ResumeScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * One-to-One relationship with Resume
     * Each resume has exactly one ResumeScore
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "resume_id",
            nullable = false,
            unique = true
    )
    private Resume resume;

    @Column(name = "overall_score", nullable = false)
    private Integer overallScore;

    @Column(name = "ats_score", nullable = false)
    private Integer atsScore;

    @Column(name = "text_ats_prediction")
    private Integer textAtsPrediction;

    @Column(name = "backend_format_score")
    private Double backendFormatScore;

    @Column(name = "skill_score", nullable = false)
    private Integer skillScore;

    @Column(name = "experience_score", nullable = false)
    private Integer experienceScore;

    @Column(name = "keyword_score")
    private Integer keywordScore;

    @Column(name = "semantic_score")
    private Integer semanticScore;

    @Column(name = "text_quality_score")
    private Integer textQualityScore;

    @Column(name = "quantification_score")
    private Integer quantificationScore;

    @Column(name = "missing_skills", columnDefinition = "TEXT")
    private String missingSkills;

    @Column(name = "critical_missing_skills", columnDefinition = "TEXT")
    private String criticalMissingSkills;

    @Column(name = "optional_missing_skills", columnDefinition = "TEXT")
    private String optionalMissingSkills;

    @Column(name = "skills_found", columnDefinition = "TEXT")
    private String skillsFound;

    @Column(name = "recommended_keywords", columnDefinition = "TEXT")
    private String recommendedKeywords;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "job_role", length = 100)
    private String jobRole;

    @Column(name = "professionalism_score")
    private Double professionalismScore;

    @Column(name = "word_quality_score")
    private Integer wordQualityScore;

    @Column(name = "weak_words_found")
    private Integer weakWordsFound;

    @Column(name = "weak_verbs_found")
    private Integer weakVerbsFound;

    @Column(name = "generic_phrases_found")
    private Integer genericPhrasesFound;

    @Column(name = "word_quality_improvements", columnDefinition = "TEXT")
    private String wordQualityImprovements;

    // ── v2.0 Enhanced Fields ──────────────────────────────────────────────────

    /** Confidence % (0-100) from /analyze-enhanced */
    @Column(name = "confidence")
    private Double confidence;

    /** Human-readable score interpretation from /analyze-enhanced */
    @Column(name = "interpretation", length = 500)
    private String interpretation;

    /** Auto-detected industry name from /analyze-enhanced */
    @Column(name = "detected_industry", length = 100)
    private String detectedIndustry;

    /** Industry-specific score (0-100) from /analyze-enhanced */
    @Column(name = "industry_score")
    private Double industryScore;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // ---------------- CONSTRUCTORS ----------------

    public ResumeScore() {
        this.createdAt = LocalDateTime.now();
    }

    // ---------------- GETTERS & SETTERS ----------------

    public Long getId() {
        return id;
    }

    public Resume getResume() {
        return resume;
    }

    public void setResume(Resume resume) {
        this.resume = resume;
    }

    public Integer getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Integer overallScore) {
        this.overallScore = overallScore;
    }

    public Integer getAtsScore() {
        return atsScore;
    }

    public void setAtsScore(Integer atsScore) {
        this.atsScore = atsScore;
    }

    public Integer getTextAtsPrediction() {
        return textAtsPrediction;
    }

    public void setTextAtsPrediction(Integer textAtsPrediction) {
        this.textAtsPrediction = textAtsPrediction;
    }

    public Double getBackendFormatScore() {
        return backendFormatScore;
    }

    public void setBackendFormatScore(Double backendFormatScore) {
        this.backendFormatScore = backendFormatScore;
    }

    public Integer getSkillScore() {
        return skillScore;
    }

    public void setSkillScore(Integer skillScore) {
        this.skillScore = skillScore;
    }

    public Integer getExperienceScore() {
        return experienceScore;
    }

    public void setExperienceScore(Integer experienceScore) {
        this.experienceScore = experienceScore;
    }

    public Integer getKeywordScore() {
        return keywordScore;
    }

    public void setKeywordScore(Integer keywordScore) {
        this.keywordScore = keywordScore;
    }

    public Integer getSemanticScore() {
        return semanticScore;
    }

    public void setSemanticScore(Integer semanticScore) {
        this.semanticScore = semanticScore;
    }

    public Integer getTextQualityScore() {
        return textQualityScore;
    }

    public void setTextQualityScore(Integer textQualityScore) {
        this.textQualityScore = textQualityScore;
    }

    public Integer getQuantificationScore() {
        return quantificationScore;
    }

    public void setQuantificationScore(Integer quantificationScore) {
        this.quantificationScore = quantificationScore;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getCriticalMissingSkills() {
        return criticalMissingSkills;
    }

    public void setCriticalMissingSkills(String criticalMissingSkills) {
        this.criticalMissingSkills = criticalMissingSkills;
    }

    public String getOptionalMissingSkills() {
        return optionalMissingSkills;
    }

    public void setOptionalMissingSkills(String optionalMissingSkills) {
        this.optionalMissingSkills = optionalMissingSkills;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getSkillsFound() {
        return skillsFound;
    }

    public void setSkillsFound(String skillsFound) {
        this.skillsFound = skillsFound;
    }

    public String getRecommendedKeywords() {
        return recommendedKeywords;
    }

    public void setRecommendedKeywords(String recommendedKeywords) {
        this.recommendedKeywords = recommendedKeywords;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public Double getProfessionalismScore() {
        return professionalismScore;
    }

    public void setProfessionalismScore(Double professionalismScore) {
        this.professionalismScore = professionalismScore;
    }

    public Integer getWordQualityScore() {
        return wordQualityScore;
    }

    public void setWordQualityScore(Integer wordQualityScore) {
        this.wordQualityScore = wordQualityScore;
    }

    public Integer getWeakWordsFound() {
        return weakWordsFound;
    }

    public void setWeakWordsFound(Integer weakWordsFound) {
        this.weakWordsFound = weakWordsFound;
    }

    public Integer getWeakVerbsFound() {
        return weakVerbsFound;
    }

    public void setWeakVerbsFound(Integer weakVerbsFound) {
        this.weakVerbsFound = weakVerbsFound;
    }

    public Integer getGenericPhrasesFound() {
        return genericPhrasesFound;
    }

    public void setGenericPhrasesFound(Integer genericPhrasesFound) {
        this.genericPhrasesFound = genericPhrasesFound;
    }

    public String getWordQualityImprovements() {
        return wordQualityImprovements;
    }

    public void setWordQualityImprovements(String wordQualityImprovements) {
        this.wordQualityImprovements = wordQualityImprovements;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getInterpretation() {
        return interpretation;
    }

    public void setInterpretation(String interpretation) {
        this.interpretation = interpretation;
    }

    public String getDetectedIndustry() {
        return detectedIndustry;
    }

    public void setDetectedIndustry(String detectedIndustry) {
        this.detectedIndustry = detectedIndustry;
    }

    public Double getIndustryScore() {
        return industryScore;
    }

    public void setIndustryScore(Double industryScore) {
        this.industryScore = industryScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
