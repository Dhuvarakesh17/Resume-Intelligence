package com.dk.resumeai.resumebackend.service.ml;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MlResponseDeserializationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldDeserializeExtendedAnalyzePayload() throws Exception {
        String payload = """
                {
                  "ats_score": 48.5,
                  "predicted_role": "AI Engineer",
                  "critical_missing_skills": ["Docker", "Kubernetes"],
                  "optional_missing_skills": ["Terraform"],
                  "skills_found": ["Python", "SQL"],
                  "recommended_keywords": ["Docker", "leadership"],
                  "feedback": ["Add keywords", "Use metrics"],
                  "ml_breakdown": {
                    "keyword_alignment": { "score": 67.0 },
                    "semantic_alignment": { "score": 50.0 },
                    "skill_alignment": { "score": 60.0 },
                    "experience_alignment": { "score": 30.0 },
                    "resume_quality": { "score": 72.0 },
                    "quantification": { "score": 40.0 }
                  },
                  "professionalism_score": 72.5,
                  "word_quality_analysis": {
                    "word_quality_score": 75,
                    "weak_words_found": 2,
                    "weak_verbs_found": 1,
                    "generic_phrases_found": 0,
                    "improvements": ["Replace cheap with cost-effective"]
                  }
                }
                """;

        MlResponse response = objectMapper.readValue(payload, MlResponse.class);

        assertEquals(48.5, response.getOverallScore());
        assertEquals(48.5, response.getTextAtsPrediction());
        assertEquals("AI Engineer", response.getPredictedRole());
        assertEquals(2, response.getCriticalMissingSkills().size());
        assertEquals(1, response.getOptionalMissingSkills().size());
        assertEquals(67, response.getKeywordScore());
        assertEquals(50.0, response.getSemanticScore());
        assertEquals(60.0, response.getSkillCoverage());
        assertEquals(30, response.getExperienceScore());
        assertEquals(72, response.getTextQualityScore());
        assertEquals(40, response.getQuantificationScore());
        assertEquals(72.5, response.getProfessionalismScore());
        assertNotNull(response.getWordQualityAnalysis());
        assertEquals(75, response.getWordQualityAnalysis().getWordQualityScore());
    }
}
