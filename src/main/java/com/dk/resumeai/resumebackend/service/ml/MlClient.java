package com.dk.resumeai.resumebackend.service.ml;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class MlClient {

    private static final Logger log = LoggerFactory.getLogger(MlClient.class);

    private final WebClient webClient;
    private final boolean mlServiceEnabled;
    private final String mlServiceUrl;
    private final String analyzePath;
    private final String analyzeEnhancedPath;
    private final String analyzeMlPath;
    private final String wordQualityPath;
    private final String industryScorePath;
    private final String compareResumesPath;
    private final String findBestCandidatePath;
    private final String batchProcessPath;
    private final String smartRankPath;
    private final String filterResumesPath;
    private final String rankPath;
    private final String industriesPath;
    private final String statsPath;
    private final String healthPath;
    private final int timeoutSeconds;

    public MlClient(
            WebClient.Builder builder,
            @Value("${ml.service.url:http://localhost:8000}") String mlServiceUrl,
            @Value("${ml.service.analyze-path:/analyze}") String analyzePath,
            @Value("${ml.service.analyze-enhanced-path:/analyze-enhanced}") String analyzeEnhancedPath,
            @Value("${ml.service.analyze-ml-path:/analyze-ml}") String analyzeMlPath,
            @Value("${ml.service.word-quality-path:/word-quality}") String wordQualityPath,
            @Value("${ml.service.industry-score-path:/industry-score}") String industryScorePath,
            @Value("${ml.service.compare-resumes-path:/compare-resumes}") String compareResumesPath,
            @Value("${ml.service.find-best-candidate-path:/find-best-candidate}") String findBestCandidatePath,
            @Value("${ml.service.batch-process-path:/batch-process}") String batchProcessPath,
            @Value("${ml.service.smart-rank-path:/smart-rank}") String smartRankPath,
            @Value("${ml.service.filter-resumes-path:/filter-resumes}") String filterResumesPath,
            @Value("${ml.service.rank-path:/rank}") String rankPath,
            @Value("${ml.service.industries-path:/industries}") String industriesPath,
            @Value("${ml.service.stats-path:/stats}") String statsPath,
            @Value("${ml.service.health-path:/health}") String healthPath,
            @Value("${ml.service.enabled:true}") boolean mlServiceEnabled,
            @Value("${ml.service.timeout:30}") int timeoutSeconds
    ) {
        this.mlServiceUrl = mlServiceUrl;
        this.analyzePath = analyzePath;
        this.analyzeEnhancedPath = analyzeEnhancedPath;
        this.analyzeMlPath = analyzeMlPath;
        this.wordQualityPath = wordQualityPath;
        this.industryScorePath = industryScorePath;
        this.compareResumesPath = compareResumesPath;
        this.findBestCandidatePath = findBestCandidatePath;
        this.batchProcessPath = batchProcessPath;
        this.smartRankPath = smartRankPath;
        this.filterResumesPath = filterResumesPath;
        this.rankPath = rankPath;
        this.industriesPath = industriesPath;
        this.statsPath = statsPath;
        this.healthPath = healthPath;
        this.mlServiceEnabled = mlServiceEnabled;
        this.timeoutSeconds = timeoutSeconds;

        this.webClient = builder
                .baseUrl(mlServiceUrl)
                .build();
    }

    // ─── v1.0: Core Analysis ───────────────────────────────────────────────────

    public MlResponse analyze(String resumeText, String jobDesc) {
        if (!mlServiceEnabled) {
            log.warn("ML service is disabled. Returning default response.");
            return getDefaultResponse();
        }
        if ((resumeText == null || resumeText.isBlank()) || (jobDesc == null || jobDesc.isBlank())) {
            throw new RuntimeException("Resume text or job description is empty - ML cannot analyze");
        }
        log.info("Sending ML analyze request to: {}{}", mlServiceUrl, analyzePath);
        try {
            return post(analyzePath, new MlRequest(resumeText, jobDesc), MlResponse.class);
        } catch (WebClientRequestException e) {
            log.error("ML service unavailable at {}: {}", mlServiceUrl, e.getMessage());
            return getDefaultResponse();
        } catch (Exception e) {
            log.error("Unexpected error calling ML /analyze", e);
            return getDefaultResponse();
        }
    }

    // ─── v2.0: Enhanced ML Analysis ───────────────────────────────────────────

    public EnhancedMlResponse analyzeEnhanced(String resumeText, String jobDesc) {
        if (!mlServiceEnabled) return null;
        log.info("Sending enhanced ML request to: {}{}", mlServiceUrl, analyzeEnhancedPath);
        try {
            return post(analyzeEnhancedPath, new MlRequest(resumeText, jobDesc), EnhancedMlResponse.class);
        } catch (Exception e) {
            log.error("Error calling ML /analyze-enhanced: {}", e.getMessage());
            return null;
        }
    }

    public Map<String, Object> analyzeMl(String resumeText, String jobDesc) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending advanced ML request to: {}{}", mlServiceUrl, analyzeMlPath);
        try {
            return postForMap(analyzeMlPath, new MlRequest(resumeText, jobDesc));
        } catch (Exception e) {
            log.error("Error calling ML /analyze-ml: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> getWordQuality(String resumeText) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending word-quality request to: {}{}", mlServiceUrl, wordQualityPath);
        try {
            return postForMap(wordQualityPath, Map.of("resume_text", resumeText));
        } catch (Exception e) {
            log.error("Error calling ML /word-quality: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> getIndustryScore(String resumeText, String jobDesc) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending industry-score request to: {}{}", mlServiceUrl, industryScorePath);
        try {
            return postForMap(industryScorePath, new MlRequest(resumeText, jobDesc != null ? jobDesc : ""));
        } catch (Exception e) {
            log.error("Error calling ML /industry-score: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> compareResumes(Map<String, Object> request) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending compare-resumes request to: {}{}", mlServiceUrl, compareResumesPath);
        try {
            return postForMap(compareResumesPath, request);
        } catch (Exception e) {
            log.error("Error calling ML /compare-resumes: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> findBestCandidate(Map<String, Object> request) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending find-best-candidate request to: {}{}", mlServiceUrl, findBestCandidatePath);
        try {
            return postForMap(findBestCandidatePath, request);
        } catch (Exception e) {
            log.error("Error calling ML /find-best-candidate: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> batchProcess(Map<String, Object> request) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending batch-process request to: {}{}", mlServiceUrl, batchProcessPath);
        try {
            return postForMap(batchProcessPath, request);
        } catch (Exception e) {
            log.error("Error calling ML /batch-process: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> smartRank(Map<String, Object> request) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending smart-rank request to: {}{}", mlServiceUrl, smartRankPath);
        try {
            return postForMap(smartRankPath, request);
        } catch (Exception e) {
            log.error("Error calling ML /smart-rank: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> filterResumes(Map<String, Object> request) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending filter-resumes request to: {}{}", mlServiceUrl, filterResumesPath);
        try {
            return postForMap(filterResumesPath, request);
        } catch (Exception e) {
            log.error("Error calling ML /filter-resumes: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> rank(Map<String, Object> request) {
        if (!mlServiceEnabled) return Map.of("status", "disabled");
        log.info("Sending rank request to: {}{}", mlServiceUrl, rankPath);
        try {
            return postForMap(rankPath, request);
        } catch (Exception e) {
            log.error("Error calling ML /rank: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    // ─── v2.0: GET Endpoints ──────────────────────────────────────────────────

    public Map<String, Object> getHealth() {
        log.info("Checking ML health at: {}{}", mlServiceUrl, healthPath);
        try {
            return webClient.get()
                    .uri(healthPath)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();
        } catch (Exception e) {
            log.error("Error calling ML /health: {}", e.getMessage());
            return Map.of("status", "unavailable", "error", e.getMessage());
        }
    }

    public Map<String, Object> getIndustries() {
        log.info("Fetching industries from: {}{}", mlServiceUrl, industriesPath);
        try {
            return webClient.get()
                    .uri(industriesPath)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();
        } catch (Exception e) {
            log.error("Error calling ML /industries: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> getStats() {
        log.info("Fetching stats from: {}{}", mlServiceUrl, statsPath);
        try {
            return webClient.get()
                    .uri(statsPath)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();
        } catch (Exception e) {
            log.error("Error calling ML /stats: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private <T> T post(String path, Object body, Class<T> responseType) {
        return webClient.post()
                .uri(path)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block();
    }

    private Map<String, Object> postForMap(String path, Object body) {
        return webClient.post()
                .uri(path)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block();
    }

    private MlResponse getDefaultResponse() {
        MlResponse defaultResponse = new MlResponse();
        defaultResponse.setOverallScore(0.0);
        defaultResponse.setSemanticScore(0.0);
        defaultResponse.setSkillCoverage(0.0);
        defaultResponse.setExperienceScore(0);
        defaultResponse.setPredictedRole("Unknown");
        defaultResponse.setMissingSkills(List.of());
        defaultResponse.setSkillsFound(List.of());
        defaultResponse.setRecommendedKeywords(List.of());
        defaultResponse.setFeedback(List.of());
        defaultResponse.setProfessionalismScore(0.0);
        log.info("Returning default ML response with 0 scores");
        return defaultResponse;
    }
}
