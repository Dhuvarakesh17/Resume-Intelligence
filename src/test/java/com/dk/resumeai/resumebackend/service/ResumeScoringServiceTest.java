package com.dk.resumeai.resumebackend.service;

import com.dk.resumeai.resumebackend.model.entity.Resume;
import com.dk.resumeai.resumebackend.model.entity.ResumeScore;
import com.dk.resumeai.resumebackend.repository.ResumeScoreRepository;
import com.dk.resumeai.resumebackend.service.ml.MlResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeScoringServiceTest {

    @Mock
    private ResumeScoreRepository resumeScoreRepository;

    @InjectMocks
    private ResumeScoringService resumeScoringService;

    @Test
    void shouldUpsertAndPersistExtendedMlFields() {
        Resume resume = new Resume();
        ReflectionTestUtils.setField(resume, "id", 12L);

        ResumeScore existing = new ResumeScore();
        existing.setMissingSkills("old");

        when(resumeScoreRepository.findByResumeId(12L)).thenReturn(Optional.of(existing));
        when(resumeScoreRepository.save(any(ResumeScore.class))).thenAnswer(inv -> inv.getArgument(0));

        MlResponse ml = new MlResponse();
        ml.setAtsScore(90.0);
        ml.setSkillCoverage(80.1);
        ml.setPredictedRole("Backend Engineer");
        ml.setMissingSkills(List.of("Kubernetes"));
        ml.setCriticalMissingSkills(List.of("Kubernetes"));
        ml.setOptionalMissingSkills(List.of("GraphQL"));
        ml.setSkillsFound(List.of("Java", "Spring Boot"));
        ml.setRecommendedKeywords(List.of("Docker", "Leadership"));
        ml.setFeedback(List.of("Quantify impact"));
        ml.setProfessionalismScore(66.5);

        MlResponse.MlBreakdown breakdown = new MlResponse.MlBreakdown();
        MlResponse.ScoreComponent keyword = new MlResponse.ScoreComponent();
        keyword.setScore(77.0);
        breakdown.setKeywordAlignment(keyword);

        MlResponse.ScoreComponent semantic = new MlResponse.ScoreComponent();
        semantic.setScore(88.9);
        breakdown.setSemanticAlignment(semantic);

        MlResponse.ScoreComponent skill = new MlResponse.ScoreComponent();
        skill.setScore(80.1);
        breakdown.setSkillAlignment(skill);

        MlResponse.ScoreComponent exp = new MlResponse.ScoreComponent();
        exp.setScore(70.0);
        breakdown.setExperienceAlignment(exp);

        MlResponse.ScoreComponent qualityScore = new MlResponse.ScoreComponent();
        qualityScore.setScore(81.0);
        breakdown.setResumeQuality(qualityScore);

        MlResponse.ScoreComponent quant = new MlResponse.ScoreComponent();
        quant.setScore(64.0);
        breakdown.setQuantification(quant);
        ml.setMlBreakdown(breakdown);

        MlResponse.WordQualityAnalysis quality = new MlResponse.WordQualityAnalysis();
        quality.setWordQualityScore(74);
        quality.setWeakWordsFound(2);
        quality.setWeakVerbsFound(1);
        quality.setGenericPhrasesFound(0);
        quality.setImprovements(List.of("Replace worked on with engineered"));
        ml.setWordQualityAnalysis(quality);

        ResumeScore saved = resumeScoringService.scoreResume(resume, ml, 80.0);

        assertEquals(resume, saved.getResume());
        assertEquals(89, saved.getOverallScore());
        assertEquals(89, saved.getAtsScore());
        assertEquals(90, saved.getTextAtsPrediction());
        assertEquals(80.0, saved.getBackendFormatScore());
        assertEquals("Kubernetes, GraphQL", saved.getMissingSkills());
        assertEquals("Kubernetes", saved.getCriticalMissingSkills());
        assertEquals("GraphQL", saved.getOptionalMissingSkills());
        assertEquals(77, saved.getKeywordScore());
        assertEquals(88, saved.getSemanticScore());
        assertEquals(81, saved.getTextQualityScore());
        assertEquals(64, saved.getQuantificationScore());
        assertEquals("Java, Spring Boot", saved.getSkillsFound());
        assertEquals(66.5, saved.getProfessionalismScore());
        assertEquals(74, saved.getWordQualityScore());
        assertEquals("Replace worked on with engineered", saved.getWordQualityImprovements());
    }

    @Test
    void shouldFallbackToTextAtsWhenFormatScoreMissing() {
        Resume resume = new Resume();
        ReflectionTestUtils.setField(resume, "id", 13L);

        when(resumeScoreRepository.findByResumeId(13L)).thenReturn(Optional.empty());
        when(resumeScoreRepository.save(any(ResumeScore.class))).thenAnswer(inv -> inv.getArgument(0));

        MlResponse ml = new MlResponse();
        ml.setAtsScore(10.0);
        ml.setSkillCoverage(30.0);
        ml.setExperienceScore(40);

        ResumeScore saved = resumeScoringService.scoreResume(resume, ml, null);

        assertEquals(10, saved.getAtsScore());
        assertEquals(10, saved.getOverallScore());
        assertNull(saved.getWordQualityScore());
        assertNull(saved.getWordQualityImprovements());
    }
}
