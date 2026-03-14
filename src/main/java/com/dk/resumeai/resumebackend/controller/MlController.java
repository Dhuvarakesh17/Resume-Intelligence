package com.dk.resumeai.resumebackend.controller;

import com.dk.resumeai.resumebackend.service.ml.EnhancedMlResponse;
import com.dk.resumeai.resumebackend.service.ml.MlClient;
import com.dk.resumeai.resumebackend.service.ml.MlRequest;
import com.dk.resumeai.resumebackend.service.ml.MlResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Exposes the ML microservice (v1.0 + v2.0) through the Java backend.
 * All endpoints require JWT authentication.
 *
 * Base path: /api/ml
 *
 * v1.0 endpoints: /analyze, /rank, /word-quality
 * v2.0 endpoints: /analyze-enhanced, /analyze-ml, /industry-score,
 *                 /compare-resumes, /find-best-candidate, /batch-process,
 *                 /smart-rank, /filter-resumes
 * Info endpoints: /health, /industries, /stats
 */
@RestController
@RequestMapping("/api/ml")
public class MlController {

    private final MlClient mlClient;

    public MlController(MlClient mlClient) {
        this.mlClient = mlClient;
    }

    // ─── Info / Health ─────────────────────────────────────────────────────────

    /** GET /api/ml/health — ML service health check */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(mlClient.getHealth());
    }

    /** GET /api/ml/industries — List all 9 available industry profiles */
    @GetMapping("/industries")
    public ResponseEntity<Map<String, Object>> industries() {
        return ResponseEntity.ok(mlClient.getIndustries());
    }

    /** GET /api/ml/stats — Service version, capabilities, and model info */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(mlClient.getStats());
    }

    // ─── v1.0 Endpoints ────────────────────────────────────────────────────────

    /**
     * POST /api/ml/analyze — Core resume analysis (ATS score, skills, role prediction).
     * Body: { "resume_text": "...", "job_description": "..." }
     */
    @PostMapping("/analyze")
    public ResponseEntity<MlResponse> analyze(@RequestBody MlRequest request) {
        return ResponseEntity.ok(mlClient.analyze(request.getResumeText(), request.getJobDesc()));
    }

    /**
     * POST /api/ml/word-quality — Standalone word quality analysis (rule-based, fast).
     * Body: { "resume_text": "..." }
     */
    @PostMapping("/word-quality")
    public ResponseEntity<Map<String, Object>> wordQuality(@RequestBody Map<String, String> body) {
        String resumeText = body.get("resume_text");
        return ResponseEntity.ok(mlClient.getWordQuality(resumeText));
    }

    /**
     * POST /api/ml/rank — Rank multiple resumes by ATS score.
     * Body: { "resumes": [{"text": "..."}], "job_description": "..." }
     */
    @PostMapping("/rank")
    public ResponseEntity<Map<String, Object>> rank(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(mlClient.rank(request));
    }

    // ─── v2.0 Enhanced Endpoints ───────────────────────────────────────────────

    /**
     * POST /api/ml/analyze-enhanced — Advanced ML scoring with confidence metrics,
     * component breakdown (semantic/skills/quality), and industry analysis.
     * Body: { "resume_text": "...", "job_description": "..." }
     */
    @PostMapping("/analyze-enhanced")
    public ResponseEntity<EnhancedMlResponse> analyzeEnhanced(@RequestBody MlRequest request) {
        return ResponseEntity.ok(mlClient.analyzeEnhanced(request.getResumeText(), request.getJobDesc()));
    }

    /**
     * POST /api/ml/analyze-ml — Deep ML/NLP analysis using BERT embeddings + spaCy NER.
     * Context-aware weak word detection, industry vocabulary matching, verb strength.
     * Body: { "resume_text": "...", "job_description": "..." }
     */
    @PostMapping("/analyze-ml")
    public ResponseEntity<Map<String, Object>> analyzeMl(@RequestBody MlRequest request) {
        return ResponseEntity.ok(mlClient.analyzeMl(request.getResumeText(), request.getJobDesc()));
    }

    /**
     * POST /api/ml/industry-score — Auto-detects best-fit industry and returns
     * industry-specific scoring across 8+ specialized profiles.
     * Body: { "resume_text": "...", "job_description": "" }
     */
    @PostMapping("/industry-score")
    public ResponseEntity<Map<String, Object>> industryScore(@RequestBody MlRequest request) {
        return ResponseEntity.ok(mlClient.getIndustryScore(request.getResumeText(), request.getJobDesc()));
    }

    /**
     * POST /api/ml/compare-resumes — Side-by-side comparison of multiple resumes
     * with skill overlap matrix, rankings, strengths/weaknesses.
     * Body: { "resumes": ["...", "..."], "job_description": "...", "names": ["Alice", "Bob"] }
     */
    @PostMapping("/compare-resumes")
    public ResponseEntity<Map<String, Object>> compareResumes(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(mlClient.compareResumes(request));
    }

    /**
     * POST /api/ml/find-best-candidate — Find optimal candidate with custom
     * criteria weights (ats_match, experience, skills, completeness).
     * Body: { "resumes": ["..."], "job_description": "...", "criteria_weights": {...} }
     */
    @PostMapping("/find-best-candidate")
    public ResponseEntity<Map<String, Object>> findBestCandidate(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(mlClient.findBestCandidate(request));
    }

    /**
     * POST /api/ml/batch-process — High-performance parallel batch processing
     * for 100+ resumes with configurable worker count (1-10).
     * Body: { "resumes": [{"id": "R1", "text": "..."}], "job_description": "...", "max_workers": 4 }
     */
    @PostMapping("/batch-process")
    public ResponseEntity<Map<String, Object>> batchProcess(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(mlClient.batchProcess(request));
    }

    /**
     * POST /api/ml/smart-rank — Rank resumes by customizable criteria:
     * "ats_score" | "enhanced_score" | "industry_score".
     * Body: { "resumes": [{"id": "R1", "text": "..."}], "ranking_criteria": "enhanced_score", "max_workers": 4 }
     */
    @PostMapping("/smart-rank")
    public ResponseEntity<Map<String, Object>> smartRank(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(mlClient.smartRank(request));
    }

    /**
     * POST /api/ml/filter-resumes — Filter candidates by score thresholds,
     * required skills, industry, and confidence.
     * Body: { "resumes": [...], "filters": { "min_ats_score": 60, "required_skills": ["python"] } }
     */
    @PostMapping("/filter-resumes")
    public ResponseEntity<Map<String, Object>> filterResumes(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(mlClient.filterResumes(request));
    }
}
