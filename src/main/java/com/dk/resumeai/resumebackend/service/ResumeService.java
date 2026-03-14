package com.dk.resumeai.resumebackend.service;
import com.dk.resumeai.resumebackend.service.ml.MlClient;
import com.dk.resumeai.resumebackend.service.ml.MlResponse;
import com.dk.resumeai.resumebackend.service.ml.EnhancedMlResponse;

import com.dk.resumeai.resumebackend.model.entity.Resume;
import com.dk.resumeai.resumebackend.model.entity.User;
import com.dk.resumeai.resumebackend.repository.ResumeRepository;
import com.dk.resumeai.resumebackend.repository.ResumeScoreRepository;
import com.dk.resumeai.resumebackend.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeScoreRepository resumeScoreRepository;
    private final BlobStorageService blobStorageService;
    private final UserService userService;
    private final ResumeTextExtractorService textExtractorService;
    private final ResumeScoringService resumeScoringService;
    private final MlClient mlClient;

    public ResumeService(
            UserRepository userRepository,
            ResumeRepository resumeRepository,
            ResumeScoreRepository resumeScoreRepository,

            BlobStorageService blobStorageService,
            UserService userService,
            ResumeTextExtractorService textExtractorService,
            ResumeScoringService resumeScoringService,
            MlClient mlClient
    ) {
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
        this.resumeScoreRepository = resumeScoreRepository;
        this.blobStorageService = blobStorageService;
        this.userService=userService;
        this.textExtractorService=textExtractorService;
        this.resumeScoringService=resumeScoringService;
        this.mlClient=mlClient;
    }
    public List<Resume> getMyResumes() {

        User user = userService.getCurrentUser();
        List<Resume> resumes = resumeRepository.findAllByUserId(user.getId());
        resumes.forEach(this::attachScoreIfPresent);
        return resumes;
    }
    public Resume getResumeById(Long resumeId ){
        User user=userService.getCurrentUser();

        Resume resume = resumeRepository.findByIdAndUserId(resumeId,user.getId())
                .orElseThrow(() -> new RuntimeException("Resume not found or access denied"));
        attachScoreIfPresent(resume);
        return resume;

    }

    public Resume uploadResume(MultipartFile file, String jobDescription) throws Exception {

        // 1️⃣ Get logged-in user from JWT
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName(); // FROM JWT

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2️⃣ Upload file to Azure Blob Storage
        String blobUrl = blobStorageService.uploadResume(file, user.getId());

        // 3️⃣ Extract resume text using Apache Tika
        long parseStartNs = System.nanoTime();
        String extractedText = textExtractorService.extractText(file);
        long backendParseTimeMs = (System.nanoTime() - parseStartNs) / 1_000_000;
        Double backendFormatScore = textExtractorService.calculateFormatScore(file, extractedText);


        // (Optional) Trim to avoid huge DB text
        if (extractedText != null && extractedText.length() > 10000) {
            extractedText = extractedText.substring(0, 10000);
        }

        // 4️⃣ Save Resume entity
        Resume resume = new Resume();
        resume.setFileName(limitFileName(file.getOriginalFilename()));
        resume.setBlobUrl(blobUrl);
        resume.setExtractedText(extractedText); // 🔥 IMPORTANT
        resume.setUploadedAt(LocalDateTime.now());
        resume.setUser(user);

        Resume savedResume = resumeRepository.save(resume);

        // 5️⃣ Score resume if job description is provided
        if (jobDescription != null && !jobDescription.isBlank()) {
            try {
                // Primary analysis via /analyze
                long mlStartNs = System.nanoTime();
                MlResponse mlResult = mlClient.analyze(
                        savedResume.getExtractedText(),
                        jobDescription
                );
                long mlResponseTimeMs = (System.nanoTime() - mlStartNs) / 1_000_000;

                savedResume.setResumeScore(resumeScoringService.scoreResume(savedResume, mlResult, backendFormatScore));
                if (savedResume.getResumeScore() != null) {
                    log.info("Scoring telemetry resumeId={} ml_response_time_ms={} backend_parse_time_ms={} backend_format_score={} final_ats_score={}",
                            savedResume.getId(),
                            mlResponseTimeMs,
                            backendParseTimeMs,
                            savedResume.getResumeScore().getBackendFormatScore(),
                            savedResume.getResumeScore().getAtsScore());
                }

                // Enhanced analysis via /analyze-enhanced (adds confidence, industry, interpretation)
                try {
                    EnhancedMlResponse enhanced = mlClient.analyzeEnhanced(
                            savedResume.getExtractedText(),
                            jobDescription
                    );
                    if (enhanced != null) {
                        savedResume.setResumeScore(
                                resumeScoringService.enrichWithEnhancedScore(savedResume, enhanced)
                        );
                    }
                } catch (Exception enhancedEx) {
                    log.warn("Enhanced ML scoring skipped for resume {}: {}", savedResume.getId(), enhancedEx.getMessage());
                }

            } catch (Exception e) {
                log.error("ML scoring failed for resume {}", savedResume.getId(), e);
            }
        } else {
            log.info("No job description provided, skipping ML analysis for resume {} (backend_parse_time_ms={} backend_format_score={})",
                    savedResume.getId(), backendParseTimeMs, backendFormatScore);
        }

        return savedResume;


    }



    private void attachScoreIfPresent(Resume resume) {
        resumeScoreRepository.findByResumeId(resume.getId())
                .ifPresent(resume::setResumeScore);
    }

    private String limitFileName(String originalName) {
        String fallback = "resume";
        if (originalName == null || originalName.isBlank()) {
            return fallback;
        }
        return originalName.length() > 255 ? originalName.substring(0, 255) : originalName;
    }
}
