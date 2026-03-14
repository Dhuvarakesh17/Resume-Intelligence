package com.dk.resumeai.resumebackend.model.dto;

import com.dk.resumeai.resumebackend.model.entity.ResumeScore;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ResumeScoreResponse {

	private Integer overallScore;
	private Integer atsScore;
	private Integer textAtsPrediction;
	private Double backendFormatScore;
	private Integer keywordScore;
	private Integer semanticScore;
	private Integer skillScore;
	private Integer experienceScore;
	private Integer textQualityScore;
	private Integer quantificationScore;
	private String predictedRole;
	private List<String> missingSkills;
	private List<String> criticalMissingSkills;
	private List<String> optionalMissingSkills;
	private List<String> skillsFound;
	private List<String> recommendedKeywords;
	private List<String> feedback;
	private Double professionalismScore;
	private Integer wordQualityScore;
	private Integer weakWordsFound;
	private Integer weakVerbsFound;
	private Integer genericPhrasesFound;
	private List<String> wordQualityImprovements;

	// ── v2.0 Enhanced Fields ─────────────────────────────────────────────────

	/** Prediction confidence % (0-100). Null if enhanced analysis was not run. */
	private Double confidence;

	/** Human-readable score interpretation (e.g. "High confidence - Good match"). */
	private String interpretation;

	/** Auto-detected industry (e.g. "Software Engineering"). */
	private String detectedIndustry;

	/** Industry-specific score (0-100). */
	private Double industryScore;

	public static ResumeScoreResponse fromEntity(ResumeScore score) {
		if (score == null) {
			return null;
		}

		ResumeScoreResponse response = new ResumeScoreResponse();
		response.overallScore = score.getOverallScore();
		response.atsScore = score.getAtsScore();
		response.textAtsPrediction = score.getTextAtsPrediction();
		response.backendFormatScore = score.getBackendFormatScore();
		response.keywordScore = score.getKeywordScore();
		response.semanticScore = score.getSemanticScore();
		response.skillScore = score.getSkillScore();
		response.experienceScore = score.getExperienceScore();
		response.textQualityScore = score.getTextQualityScore();
		response.quantificationScore = score.getQuantificationScore();
		response.predictedRole = score.getJobRole();
		response.missingSkills = split(score.getMissingSkills(), ", ");
		response.criticalMissingSkills = split(score.getCriticalMissingSkills(), ", ");
		response.optionalMissingSkills = split(score.getOptionalMissingSkills(), ", ");
		response.skillsFound = split(score.getSkillsFound(), ", ");
		response.recommendedKeywords = split(score.getRecommendedKeywords(), ", ");
		response.feedback = split(score.getFeedback(), " \\|\\| ");
		response.professionalismScore = score.getProfessionalismScore();
		response.wordQualityScore = score.getWordQualityScore();
		response.weakWordsFound = score.getWeakWordsFound();
		response.weakVerbsFound = score.getWeakVerbsFound();
		response.genericPhrasesFound = score.getGenericPhrasesFound();
		response.wordQualityImprovements = split(score.getWordQualityImprovements(), " \\|\\| ");
		response.confidence = score.getConfidence();
		response.interpretation = score.getInterpretation();
		response.detectedIndustry = score.getDetectedIndustry();
		response.industryScore = score.getIndustryScore();
		return response;
	}

	private static List<String> split(String value, String delimiterRegex) {
		if (value == null || value.isBlank()) {
			return Collections.emptyList();
		}
		return Arrays.stream(value.split(delimiterRegex))
				.map(String::trim)
				.filter(s -> !s.isBlank())
				.toList();
	}

	public Integer getOverallScore() {
		return overallScore;
	}

	public Integer getAtsScore() {
		return atsScore;
	}

	public Integer getTextAtsPrediction() {
		return textAtsPrediction;
	}

	public Double getBackendFormatScore() {
		return backendFormatScore;
	}

	public Integer getKeywordScore() {
		return keywordScore;
	}

	public Integer getSemanticScore() {
		return semanticScore;
	}

	public Integer getSkillScore() {
		return skillScore;
	}

	public Integer getExperienceScore() {
		return experienceScore;
	}

	public Integer getTextQualityScore() {
		return textQualityScore;
	}

	public Integer getQuantificationScore() {
		return quantificationScore;
	}

	public String getPredictedRole() {
		return predictedRole;
	}

	public List<String> getMissingSkills() {
		return missingSkills;
	}

	public List<String> getCriticalMissingSkills() {
		return criticalMissingSkills;
	}

	public List<String> getOptionalMissingSkills() {
		return optionalMissingSkills;
	}

	public List<String> getSkillsFound() {
		return skillsFound;
	}

	public List<String> getRecommendedKeywords() {
		return recommendedKeywords;
	}

	public List<String> getFeedback() {
		return feedback;
	}

	public Double getProfessionalismScore() {
		return professionalismScore;
	}

	public Integer getWordQualityScore() {
		return wordQualityScore;
	}

	public Integer getWeakWordsFound() {
		return weakWordsFound;
	}

	public Integer getWeakVerbsFound() {
		return weakVerbsFound;
	}

	public Integer getGenericPhrasesFound() {
		return genericPhrasesFound;
	}

	public List<String> getWordQualityImprovements() {
		return wordQualityImprovements;
	}

	public Double getConfidence() {
		return confidence;
	}

	public String getInterpretation() {
		return interpretation;
	}

	public String getDetectedIndustry() {
		return detectedIndustry;
	}

	public Double getIndustryScore() {
		return industryScore;
	}
}
