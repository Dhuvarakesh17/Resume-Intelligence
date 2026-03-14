# Resume API — Response Contract

> **Version:** 2.0  
> All authenticated endpoints require a valid JWT (`Authorization: Bearer <token>`).  
> All score values are normalised to **0 – 100** (integers) unless noted as `Double`.

---

## Endpoints

| Method | Path | Response Shape | Description |
|--------|------|---------------|-------------|
| `POST` | `/api/auth/register` | `String` | Creates a user using email/password (`"User registered successfully"`) |
| `POST` | `/api/auth/login` | `{ token: string }` | Authenticates email/password and returns app JWT |
| `POST` | `/api/auth/google` | `{ token: string }` | Verifies Google identity (ID token or auth code) and returns app JWT |
| `GET` | `/api/resumes` | `ResumeListItem[]` | Lightweight list of the user's resumes |
| `GET` | `/api/resumes/{id}` | `ResumeDetailResponse` | Full detail including extracted text and complete score breakdown |
| `POST` | `/api/resumes/upload` | `ResumeDetailResponse` | Upload & score a resume |

---

## `ResumeListItem` — List Endpoint Shape

Returned by `GET /api/resumes`.  
Intentionally **omits** `extractedText` and verbose score lists to keep the response lightweight.

```jsonc
{
  "resumeId":   42,                             // Long
  "fileName":   "john_doe_resume.pdf",          // String
  "fileType":   "pdf",                          // "pdf" | "docx" | "doc" — lowercase
  "uploadedAt": "2025-06-01T10:30:00",          // ISO-8601 LocalDateTime
  "blobUrl":    "https://…blob.core.windows.net/…?sv=…",  // Absolute Azure SAS URL
  "previewUrl": "https://…",                    // blobUrl for PDF; Google Docs viewer for DOCX
  "score": {                                    // null if no job description was provided
    "overallScore":        78,                  // Integer 0-100
    "atsScore":            82,                  // Integer 0-100 (final backend ATS)
    "textAtsPrediction":   84,                  // Integer 0-100 (raw ML text ATS)
    "backendFormatScore":  71.5,                // Double  0-100 (backend parse/layout score)
    "skillScore":          75,                  // Integer 0-100
    "experienceScore":     70,                  // Integer 0-100
    "professionalismScore": 85.5,               // Double  0-100 (null if not analysed)
    "confidence":          90.0,                // Double  0-100 (null if v2.0 not run)
    "interpretation":      "High confidence – Good match", // String | null
    "detectedIndustry":    "Software Engineering",          // String | null
    "industryScore":       88.0                 // Double  0-100 (null if v2.0 not run)
  }
}
```

---

## `ResumeDetailResponse` — Detail / Upload Endpoint Shape

Returned by `GET /api/resumes/{id}` and `POST /api/resumes/upload`.  
**All** score sub-fields are included, plus extracted text.

```jsonc
{
  "resumeId":    42,
  "fileName":    "john_doe_resume.pdf",
  "fileType":    "pdf",
  "uploadedAt":  "2025-06-01T10:30:00",
  "blobUrl":     "https://…",
  "previewUrl":  "https://…",
  "extractedText": "John Doe\nSoftware Engineer…", // Raw text (≤ 10 000 chars)
  "resumeText":    "…",                             // Alias for extractedText
  "score": {                                        // null if no job description provided
    // ── Core Scores (Integer 0-100) ─────────────────────────────────────────
    "overallScore":        78,
    "atsScore":            82, // final_ats_score
    "textAtsPrediction":   84,
    "backendFormatScore":  71.5,
    "keywordScore":        79,
    "semanticScore":       82,
    "skillScore":          75,
    "experienceScore":     70,
    "textQualityScore":    68,
    "quantificationScore": 61,
    "predictedRole":       "Backend Java Developer",

    // ── Lists ────────────────────────────────────────────────────────────────
    "missingSkills":        ["Docker", "Kubernetes"],
    "criticalMissingSkills": ["Docker"],
    "optionalMissingSkills": ["Kubernetes"],
    "skillsFound":          ["Spring Boot", "REST APIs", "PostgreSQL"],
    "recommendedKeywords":  ["microservices", "CI/CD", "AWS"],
    "feedback":             ["Add quantified achievements", "Improve summary section"],

    // ── Word Quality (null when word-quality analysis was not run) ───────────
    "professionalismScore":  85.5,   // Double 0-100
    "wordQualityScore":      80,     // Integer 0-100
    "weakWordsFound":        3,      // Integer count
    "weakVerbsFound":        1,      // Integer count
    "genericPhrasesFound":   2,      // Integer count
    "wordQualityImprovements": ["Replace 'responsible for' with action verbs"],

    // ── v2.0 Enhanced (null when enhanced analysis was not run) ─────────────
    "confidence":        90.0,                       // Double 0-100
    "interpretation":    "High confidence – Good match",
    "detectedIndustry":  "Software Engineering",
    "industryScore":     88.0                        // Double 0-100
  }
}
```

---

## Score Field Reference

| Field | Type | Range | Source | Notes |
|-------|------|-------|--------|-------|
| `overallScore` | `Integer` | 0 – 100 | v1.0 `/analyze`; may be overridden by v2.0 `finalScore` | |
| `textAtsPrediction` | `Integer` | 0 – 100 | `ats_score` from ML response | Text-only ATS prediction |
| `backendFormatScore` | `Double` | 0 – 100 | Backend parse/layout scoring | Null when no document artifact |
| `atsScore` | `Integer` | 0 – 100 | `textAtsPrediction * 0.85 + backendFormatScore * 0.15` | Falls back to `textAtsPrediction` when format score is null |
| `skillScore` | `Integer` | 0 – 100 | `ml_breakdown.skill_alignment.score` | |
| `experienceScore` | `Integer` | 0 – 100 | `ml_breakdown.experience_alignment.score` | |
| `keywordScore` | `Integer` | 0 – 100 | `ml_breakdown.keyword_alignment.score` | |
| `semanticScore` | `Integer` | 0 – 100 | `ml_breakdown.semantic_alignment.score` | |
| `textQualityScore` | `Integer` | 0 – 100 | `ml_breakdown.resume_quality.score` | |
| `quantificationScore` | `Integer` | 0 – 100 | `ml_breakdown.quantification.score` | |
| `professionalismScore` | `Double` | 0 – 100 | `professionalism_score` from v1.0 `/analyze` | Always normalised to 0-100 server-side |
| `wordQualityScore` | `Integer` | 0 – 100 | `word_quality_analysis` from v1.0 | |
| `confidence` | `Double` | 0 – 100 | v2.0 `/analyze-enhanced` | Null if enhanced analysis skipped |
| `industryScore` | `Double` | 0 – 100 | `industry_analysis.industry_score` from v2.0 | |

> **All score ranges are 0 – 100.** Frontend should not multiply/divide by 100.

---

## `fileType` & `previewUrl` Behaviour

| `fileName` ends with | `fileType` | `previewUrl` |
|----------------------|-----------|--------------|
| `.pdf` | `"pdf"` | Same as `blobUrl` (direct Azure SAS URL) — works in `<iframe>` |
| `.docx` / `.doc` | `"docx"` / `"doc"` | `https://docs.google.com/viewer?url=<blobUrl>&embedded=true` |
| Unknown | `"pdf"` (default) | Same as `blobUrl` |

---

## Error Responses

```jsonc
// 404 – Resume not found or belongs to another user
{ "error": "Resume not found or access denied" }

// 401 – Missing / expired JWT
{ "error": "Unauthorized" }
```
