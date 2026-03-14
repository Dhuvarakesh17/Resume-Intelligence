package com.dk.resumeai.resumebackend.service.ml;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EnhancedMlResponse {

    private String status;

    @JsonAlias("final_score")
    private Double finalScore;

    private Double confidence;

    private String interpretation;

    private Map<String, ComponentScore> components;

    private List<String> recommendations;

    @JsonAlias("industry_analysis")
    private IndustryAnalysis industryAnalysis;

    @JsonAlias("model_version")
    private String modelVersion;

    // ---- Getters & Setters ----

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getFinalScore() { return finalScore; }
    public void setFinalScore(Double finalScore) { this.finalScore = finalScore; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getInterpretation() { return interpretation; }
    public void setInterpretation(String interpretation) { this.interpretation = interpretation; }

    public Map<String, ComponentScore> getComponents() { return components; }
    public void setComponents(Map<String, ComponentScore> components) { this.components = components; }

    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }

    public IndustryAnalysis getIndustryAnalysis() { return industryAnalysis; }
    public void setIndustryAnalysis(IndustryAnalysis industryAnalysis) { this.industryAnalysis = industryAnalysis; }

    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }

    // ---- Nested: ComponentScore ----

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ComponentScore {
        private Double score;
        private Double confidence;
        private Double weight;

        public Double getScore() { return score; }
        public void setScore(Double score) { this.score = score; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }

        public Double getWeight() { return weight; }
        public void setWeight(Double weight) { this.weight = weight; }
    }

    // ---- Nested: IndustryAnalysis ----

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IndustryAnalysis {

        @JsonAlias("best_fit_industry")
        private String bestFitIndustry;

        @JsonAlias("industry_score")
        private Double industryScore;

        private Double confidence;

        @JsonAlias("skill_coverage")
        private Double skillCoverage;

        @JsonAlias("matching_skills")
        private List<String> matchingSkills;

        @JsonAlias("missing_key_skills")
        private List<String> missingKeySkills;

        @JsonAlias("recommended_certifications")
        private List<String> recommendedCertifications;

        public String getBestFitIndustry() { return bestFitIndustry; }
        public void setBestFitIndustry(String bestFitIndustry) { this.bestFitIndustry = bestFitIndustry; }

        public Double getIndustryScore() { return industryScore; }
        public void setIndustryScore(Double industryScore) { this.industryScore = industryScore; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }

        public Double getSkillCoverage() { return skillCoverage; }
        public void setSkillCoverage(Double skillCoverage) { this.skillCoverage = skillCoverage; }

        public List<String> getMatchingSkills() { return matchingSkills; }
        public void setMatchingSkills(List<String> matchingSkills) { this.matchingSkills = matchingSkills; }

        public List<String> getMissingKeySkills() { return missingKeySkills; }
        public void setMissingKeySkills(List<String> missingKeySkills) { this.missingKeySkills = missingKeySkills; }

        public List<String> getRecommendedCertifications() { return recommendedCertifications; }
        public void setRecommendedCertifications(List<String> recommendedCertifications) { this.recommendedCertifications = recommendedCertifications; }
    }
}
