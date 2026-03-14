package com.dk.resumeai.resumebackend.service;

import com.dk.resumeai.resumebackend.model.entity.Resume;
import com.dk.resumeai.resumebackend.model.entity.ResumeScore;
import com.dk.resumeai.resumebackend.repository.ResumeScoreRepository;
import com.dk.resumeai.resumebackend.service.ml.EnhancedMlResponse;
import com.dk.resumeai.resumebackend.service.ml.MlResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ResumeScoringService {

    private static final Logger log = LoggerFactory.getLogger(ResumeScoringService.class);
    private static final double TEXT_ATS_WEIGHT = 0.85;
    private static final double BACKEND_FORMAT_WEIGHT = 0.15;

    private final ResumeScoreRepository resumeScoreRepository;

    public ResumeScoringService(ResumeScoreRepository resumeScoreRepository) {
        this.resumeScoreRepository = resumeScoreRepository;
    }

    /** Backward-compatible scoring call when backend format score is unavailable. */
    public ResumeScore scoreResume(Resume resume, MlResponse ml) {
        return scoreResume(resume, ml, null);
    }

    /** Scores a resume using text ATS prediction + optional backend format quality. */
    public ResumeScore scoreResume(Resume resume, MlResponse ml, Double backendFormatScore) {
        ResumeScore score = resumeScoreRepository.findByResumeId(resume.getId())
                .orElseGet(ResumeScore::new);

        int textAtsPrediction = clampToInt(ml.getTextAtsPrediction());
        int finalAtsScore = computeFinalAtsScore(textAtsPrediction, backendFormatScore);

        score.setResume(resume);
        // Compatibility: overallScore is now aligned with ATS score.
        score.setOverallScore(finalAtsScore);
        score.setAtsScore(finalAtsScore);
        score.setTextAtsPrediction(textAtsPrediction);
        score.setBackendFormatScore(backendFormatScore != null ? clampToRange(backendFormatScore, 0, 100) : null);

        score.setKeywordScore(ml.getKeywordScore());
        score.setSemanticScore(clampToInt(ml.getSemanticScore()));
        score.setSkillScore(clampToInt(ml.getSkillCoverage()));
        score.setExperienceScore(ml.getExperienceScore() != null ? ml.getExperienceScore() : 0);
        score.setTextQualityScore(ml.getTextQualityScore());
        score.setQuantificationScore(ml.getQuantificationScore());

        score.setJobRole(ml.getPredictedRole());
        score.setCriticalMissingSkills(joinOrNull(ml.getCriticalMissingSkills()));
        score.setOptionalMissingSkills(joinOrNull(ml.getOptionalMissingSkills()));
        score.setMissingSkills(resolveCombinedMissingSkills(ml));
        score.setSkillsFound(joinOrNull(ml.getSkillsFound()));
        score.setRecommendedKeywords(joinOrNull(ml.getRecommendedKeywords()));
        score.setFeedback(joinOrNull(ml.getFeedback(), " || "));
        score.setProfessionalismScore(normalizeToHundred(ml.getProfessionalismScore()));

        MlResponse.WordQualityAnalysis wordQuality = ml.getWordQualityAnalysis();
        if (wordQuality != null) {
            score.setWordQualityScore(wordQuality.getWordQualityScore());
            score.setWeakWordsFound(wordQuality.getWeakWordsFound());
            score.setWeakVerbsFound(wordQuality.getWeakVerbsFound());
            score.setGenericPhrasesFound(wordQuality.getGenericPhrasesFound());
            score.setWordQualityImprovements(joinOrNull(wordQuality.getImprovements(), " || "));
        } else {
            score.setWordQualityScore(null);
            score.setWeakWordsFound(null);
            score.setWeakVerbsFound(null);
            score.setGenericPhrasesFound(null);
            score.setWordQualityImprovements(null);
        }

        log.info("Scoring computed for resume {}: text_ats_prediction={}, backend_format_score={}, final_ats_score={}",
                resume.getId(), textAtsPrediction, score.getBackendFormatScore(), finalAtsScore);

        score.setCreatedAt(LocalDateTime.now());
        return resumeScoreRepository.save(score);
    }

    /**
     * Enriches an existing ResumeScore with v2.0 enhanced ML data
     * (confidence, interpretation, detected industry, industry score).
     * Expects the score to already be persisted via {@link #scoreResume}.
     */
    public ResumeScore enrichWithEnhancedScore(Resume resume, EnhancedMlResponse enhanced) {
        if (enhanced == null) return null;

        ResumeScore score = resumeScoreRepository.findByResumeId(resume.getId())
                .orElseGet(ResumeScore::new);

        score.setResume(resume);
        score.setConfidence(enhanced.getConfidence());
        score.setInterpretation(enhanced.getInterpretation());

        EnhancedMlResponse.IndustryAnalysis industry = enhanced.getIndustryAnalysis();
        if (industry != null) {
            score.setDetectedIndustry(industry.getBestFitIndustry());
            score.setIndustryScore(industry.getIndustryScore());
        }

        // Use recommendations as additional feedback if primary feedback is absent
        if (score.getFeedback() == null && enhanced.getRecommendations() != null) {
            score.setFeedback(joinOrNull(enhanced.getRecommendations(), " || "));
        }

        // Override overall score with the enhanced final_score when available
        if (enhanced.getFinalScore() != null) {
            score.setOverallScore((int) Math.round(enhanced.getFinalScore()));
        }

        score.setCreatedAt(LocalDateTime.now());
        return resumeScoreRepository.save(score);
    }

    private String joinOrNull(List<String> values) {
        return joinOrNull(values, ", ");
    }

    private String joinOrNull(List<String> values, String separator) {
        if (values == null || values.isEmpty()) return null;
        return String.join(separator, values);
    }

    private String resolveCombinedMissingSkills(MlResponse ml) {
        boolean hasCritical = ml.getCriticalMissingSkills() != null && !ml.getCriticalMissingSkills().isEmpty();
        boolean hasOptional = ml.getOptionalMissingSkills() != null && !ml.getOptionalMissingSkills().isEmpty();
        if (hasCritical || hasOptional) {
            List<String> combined = new ArrayList<>();
            if (hasCritical) {
                combined.addAll(ml.getCriticalMissingSkills());
            }
            if (hasOptional) {
                combined.addAll(ml.getOptionalMissingSkills());
            }
            return joinOrNull(combined);
        }
        return joinOrNull(ml.getMissingSkills());
    }

    private int computeFinalAtsScore(int textAtsPrediction, Double backendFormatScore) {
        if (backendFormatScore == null) {
            return textAtsPrediction;
        }
        double format = clampToRange(backendFormatScore, 0, 100);
        double finalScore = (textAtsPrediction * TEXT_ATS_WEIGHT) + (format * BACKEND_FORMAT_WEIGHT);
        return clampToInt(finalScore);
    }

    private int clampToInt(double value) {
        return (int) Math.round(clampToRange(value, 0, 100));
    }

    private double clampToRange(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Ensures a score value is always in the 0–100 range.
     * The ML service may return some scores as a 0–1 fraction; this converts them.
     */
    private Double normalizeToHundred(Double value) {
        if (value == null) return null;
        // Values ≤ 1.0 (and not zero) are treated as fractions and scaled up
        if (value > 0.0 && value <= 1.0) {
            return value * 100.0;
        }
        return value;
    }
}
