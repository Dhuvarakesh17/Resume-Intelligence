package com.dk.resumeai.resumebackend.service.ml;

import com.dk.resumeai.resumebackend.model.entity.Resume;
import com.dk.resumeai.resumebackend.service.ResumeScoringService;
import com.dk.resumeai.resumebackend.service.ResumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class MlAsyncService {
    private static final Logger log = LoggerFactory.getLogger(MlAsyncService.class);
    private final MlClient mlClient;
    private final ResumeScoringService scoringService;

    public MlAsyncService(MlClient mlClient, ResumeScoringService scoringService) {
        this.mlClient = mlClient;
        this.scoringService = scoringService;
    }

    @Async("mlExecutor")
    public void runMlScoring(Resume resume) {
        try {
            MlResponse ml = mlClient.analyze(
                    resume.getExtractedText(),
                    "Backend Java Developer with Spring Boot, Docker"
            );

            if (ml != null) {
                scoringService.scoreResume(resume, ml);
            }
        } catch (Exception e) {
            log.error("Async ML failed for resume {}", resume.getId(), e);
        }
    }
}

