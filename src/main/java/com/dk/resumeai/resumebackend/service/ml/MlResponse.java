package com.dk.resumeai.resumebackend.service.ml;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MlResponse {

    @JsonAlias({"ats_score", "overall_score"})
    private Double atsScore;

    @JsonAlias("semantic_score")
    private Double semanticScore;

    @JsonAlias("skill_coverage")
    private Double skillCoverage;

    @JsonAlias("experience_score")
    private Integer experienceScore;

    @JsonAlias("predicted_role")
    private String predictedRole;

    @JsonAlias("missing_skills")
    private List<String> missingSkills;

    @JsonAlias("critical_missing_skills")
    private List<String> criticalMissingSkills;

    @JsonAlias("optional_missing_skills")
    private List<String> optionalMissingSkills;

    @JsonAlias("skills_found")
    private List<String> skillsFound;

    @JsonAlias("recommended_keywords")
    private List<String> recommendedKeywords;

    @JsonAlias({"feedback_items", "feedback"})
    private List<String> feedback;

    @JsonAlias("professionalism_score")
    private Double professionalismScore;

    @JsonAlias("word_quality_analysis")
    private WordQualityAnalysis wordQualityAnalysis;

    @JsonAlias("ml_breakdown")
    private MlBreakdown mlBreakdown;

    public double getTextAtsPrediction() {
        return valueOrZero(atsScore);
    }

    /** Compatibility accessor: overall score now mirrors text ATS prediction. */
    public double getOverallScore() {
        return getTextAtsPrediction();
    }

    public double getSemanticScore() {
        Double fromBreakdown = extractBreakdownScore(mlBreakdown != null ? mlBreakdown.getSemanticAlignment() : null);
        return fromBreakdown != null ? fromBreakdown : valueOrZero(semanticScore);
    }

    public double getSkillCoverage() {
        Double fromBreakdown = extractBreakdownScore(mlBreakdown != null ? mlBreakdown.getSkillAlignment() : null);
        return fromBreakdown != null ? fromBreakdown : valueOrZero(skillCoverage);
    }

    public Integer getExperienceScore() {
        Double fromBreakdown = extractBreakdownScore(mlBreakdown != null ? mlBreakdown.getExperienceAlignment() : null);
        if (fromBreakdown != null) {
            return (int) Math.round(fromBreakdown);
        }
        return experienceScore;
    }

    public Integer getKeywordScore() {
        return roundedOrNull(extractBreakdownScore(mlBreakdown != null ? mlBreakdown.getKeywordAlignment() : null));
    }

    public Integer getTextQualityScore() {
        return roundedOrNull(extractBreakdownScore(mlBreakdown != null ? mlBreakdown.getResumeQuality() : null));
    }

    public Integer getQuantificationScore() {
        return roundedOrNull(extractBreakdownScore(mlBreakdown != null ? mlBreakdown.getQuantification() : null));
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

    public WordQualityAnalysis getWordQualityAnalysis() {
        return wordQualityAnalysis;
    }

    public MlBreakdown getMlBreakdown() {
        return mlBreakdown;
    }

    public void setOverallScore(double overallScore) {
        this.atsScore = overallScore;
    }

    public void setAtsScore(Double atsScore) {
        this.atsScore = atsScore;
    }

    public void setSemanticScore(double semanticScore) {
        this.semanticScore = semanticScore;
    }

    public void setSkillCoverage(double skillCoverage) {
        this.skillCoverage = skillCoverage;
    }

    public void setExperienceScore(Integer experienceScore) {
        this.experienceScore = experienceScore;
    }

    public void setPredictedRole(String predictedRole) {
        this.predictedRole = predictedRole;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public void setCriticalMissingSkills(List<String> criticalMissingSkills) {
        this.criticalMissingSkills = criticalMissingSkills;
    }

    public void setOptionalMissingSkills(List<String> optionalMissingSkills) {
        this.optionalMissingSkills = optionalMissingSkills;
    }

    public void setSkillsFound(List<String> skillsFound) {
        this.skillsFound = skillsFound;
    }

    public void setRecommendedKeywords(List<String> recommendedKeywords) {
        this.recommendedKeywords = recommendedKeywords;
    }

    public void setFeedback(List<String> feedback) {
        this.feedback = feedback;
    }

    public void setProfessionalismScore(Double professionalismScore) {
        this.professionalismScore = professionalismScore;
    }

    public void setWordQualityAnalysis(WordQualityAnalysis wordQualityAnalysis) {
        this.wordQualityAnalysis = wordQualityAnalysis;
    }

    public void setMlBreakdown(MlBreakdown mlBreakdown) {
        this.mlBreakdown = mlBreakdown;
    }

    private Double extractBreakdownScore(ScoreComponent component) {
        return component != null ? component.getScore() : null;
    }

    private Integer roundedOrNull(Double value) {
        return value == null ? null : (int) Math.round(value);
    }

    private double valueOrZero(Double value) {
        return value == null ? 0.0 : value;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MlBreakdown {

        @JsonAlias("keyword_alignment")
        private ScoreComponent keywordAlignment;

        @JsonAlias("semantic_alignment")
        private ScoreComponent semanticAlignment;

        @JsonAlias("skill_alignment")
        private ScoreComponent skillAlignment;

        @JsonAlias("experience_alignment")
        private ScoreComponent experienceAlignment;

        @JsonAlias("resume_quality")
        private ScoreComponent resumeQuality;

        @JsonAlias("quantification")
        private ScoreComponent quantification;

        public ScoreComponent getKeywordAlignment() {
            return keywordAlignment;
        }

        public void setKeywordAlignment(ScoreComponent keywordAlignment) {
            this.keywordAlignment = keywordAlignment;
        }

        public ScoreComponent getSemanticAlignment() {
            return semanticAlignment;
        }

        public void setSemanticAlignment(ScoreComponent semanticAlignment) {
            this.semanticAlignment = semanticAlignment;
        }

        public ScoreComponent getSkillAlignment() {
            return skillAlignment;
        }

        public void setSkillAlignment(ScoreComponent skillAlignment) {
            this.skillAlignment = skillAlignment;
        }

        public ScoreComponent getExperienceAlignment() {
            return experienceAlignment;
        }

        public void setExperienceAlignment(ScoreComponent experienceAlignment) {
            this.experienceAlignment = experienceAlignment;
        }

        public ScoreComponent getResumeQuality() {
            return resumeQuality;
        }

        public void setResumeQuality(ScoreComponent resumeQuality) {
            this.resumeQuality = resumeQuality;
        }

        public ScoreComponent getQuantification() {
            return quantification;
        }

        public void setQuantification(ScoreComponent quantification) {
            this.quantification = quantification;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ScoreComponent {
        private Double score;

        public Double getScore() {
            return score;
        }

        public void setScore(Double score) {
            this.score = score;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WordQualityAnalysis {

        @JsonAlias("word_quality_score")
        private Integer wordQualityScore;

        @JsonAlias("weak_words_found")
        private Integer weakWordsFound;

        @JsonAlias("weak_verbs_found")
        private Integer weakVerbsFound;

        @JsonAlias("generic_phrases_found")
        private Integer genericPhrasesFound;

        private List<String> improvements;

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

        public List<String> getImprovements() {
            return improvements;
        }

        public void setImprovements(List<String> improvements) {
            this.improvements = improvements;
        }
    }
}
