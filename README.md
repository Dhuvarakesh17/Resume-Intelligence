# Resume Backend — v2.0

A production-ready **Spring Boot 4** REST API for resume upload, storage, and intelligent ML-powered analysis.  
Integrates with the **Resume ML Microservice v2.0** (Python/FastAPI on port 8000).

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 4.0.2 (Java 25) |
| Security | Spring Security + JWT (jjwt 0.12.5) |
| Database | PostgreSQL (JPA / Hibernate) |
| File Storage | Azure Blob Storage (SAS URLs, 1-year expiry) |
| HTTP Client | WebFlux WebClient (reactive) |
| Text Extraction | Apache Tika 2.9.2 |
| ML Integration | Resume ML Microservice v2.0 (Python / FastAPI) |

---

## Architecture

```
resume-backend/
├── controller/
│   ├── AuthController.java        # POST /api/auth/register, /api/auth/login, /api/auth/google
│   ├── UserController.java        # GET/PATCH /api/users/me, POST /api/users/me/avatar
│   ├── ResumeController.java      # GET/POST /api/resumes/**
│   └── MlController.java          # All /api/ml/** proxy endpoints
├── service/
│   ├── UserService.java            # Profile CRUD + dashboard stat aggregation
│   ├── ResumeService.java          # Upload flow (Blob → Tika → ML scoring)
│   ├── ResumeScoringService.java   # Maps MlResponse → ResumeScore entity
│   ├── BlobStorageService.java     # Azure Blob upload + SAS URL generation
│   ├── ResumeTextExtractorService  # Apache Tika text extraction
│   └── ml/
│       ├── MlClient.java           # 15 WebClient methods covering all ML endpoints
│       ├── MlRequest.java          # { resume_text, job_description }
│       ├── MlResponse.java         # /analyze response DTO (v1.0)
│       ├── EnhancedMlResponse.java # /analyze-enhanced response DTO (v2.0)
│       └── MlAsyncService.java     # Async background ML scoring
├── model/
│   ├── entity/
│   │   ├── User.java               # users table (auth + profile fields)
│   │   ├── Resume.java             # resumes table
│   │   └── ResumeScore.java        # resume_scores table (v1.0 + v2.0 fields)
│   └── dto/
│       ├── RegisterRequest.java    # { email, password, name }
│       ├── UserProfileResponse.java# Full profile + dashboard stats
│       ├── UserUpdateRequest.java  # PATCH body (all optional)
│       ├── ResumeResponse.java     # Resume + extractedText + score
│       └── ResumeScoreResponse.java# Parsed score arrays
├── repository/
│   ├── UserRepository.java
│   ├── ResumeRepository.java       # countByUserId, findLastUploadedAt
│   └── ResumeScoreRepository.java  # findBestScore, findAverageScore
├── security/
│   ├── SecurityConfig.java         # JWT stateless filter chain
│   ├── JwtService.java
│   └── JwtAuthenticationFilter.java
└── config/
    ├── CorsConfig.java             # Allowed origin: localhost:3000
    ├── WebClientConfig.java
    └── AsyncConfig.java            # Thread pool for async ML tasks
```

---

## Environment Variables

Copy `.env.example` to `.env`, then set your real values:

```bash
cp .env.example .env
```

Then update `.env` at the project root:

```properties
# Server
SERVER_PORT=8080

# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/resume_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=password

# Azure Blob Storage
AZURE_STORAGE_ACCOUNT_NAME=your_account_name
AZURE_STORAGE_ACCOUNT_KEY=your_account_key
AZURE_STORAGE_CONTAINER_NAME=resumes

# JWT
JWT_SECRET=your_jwt_secret_key_here_min_32_chars

# Google OAuth (optional)
GOOGLE_OAUTH_CLIENT_ID=your_google_client_id
GOOGLE_OAUTH_CLIENT_SECRET=your_google_client_secret
# Optional overrides
# GOOGLE_OAUTH_TOKEN_URI=https://oauth2.googleapis.com/token
# GOOGLE_OAUTH_TOKEN_INFO_URI=https://oauth2.googleapis.com/tokeninfo

# ML Service
ML_SERVICE_URL=http://localhost:8000
ML_SERVICE_ENABLED=true
ML_SERVICE_TIMEOUT=30

# ML Paths (defaults — only override if needed)
ML_SERVICE_ANALYZE_PATH=/analyze
ML_SERVICE_ANALYZE_ENHANCED_PATH=/analyze-enhanced
ML_SERVICE_ANALYZE_ML_PATH=/analyze-ml
ML_SERVICE_WORD_QUALITY_PATH=/word-quality
ML_SERVICE_INDUSTRY_SCORE_PATH=/industry-score
ML_SERVICE_COMPARE_RESUMES_PATH=/compare-resumes
ML_SERVICE_FIND_BEST_CANDIDATE_PATH=/find-best-candidate
ML_SERVICE_BATCH_PROCESS_PATH=/batch-process
ML_SERVICE_SMART_RANK_PATH=/smart-rank
ML_SERVICE_FILTER_RESUMES_PATH=/filter-resumes
ML_SERVICE_INDUSTRIES_PATH=/industries
ML_SERVICE_STATS_PATH=/stats
ML_SERVICE_HEALTH_PATH=/health
```

---

## Running

```bash
# 1. Start PostgreSQL
# 2. Start ML microservice (port 8000)
cd ml-service && uvicorn main:app --reload --port 8000
# 3. Start Spring Boot
./mvnw spring-boot:run
```

Backend: `http://localhost:8080`

---

## Authentication

Every endpoint under `/api/resumes/**`, `/api/ml/**`, and `/api/users/**` requires:
```
Authorization: Bearer <token>
```

### POST /api/auth/register
```http
POST /api/auth/register
Content-Type: application/json
```
```json
{ "email": "user@example.com", "password": "secret123", "name": "John Doe" }
```
Response: `"User registered successfully"`

### POST /api/auth/login
```http
POST /api/auth/login
Content-Type: application/json
```
```json
{ "email": "user@example.com", "password": "secret123" }
```
Response:
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

### ATS Scoring Model (current)

- ML provides text-only ATS prediction via `ats_score`.
- Backend keeps format/parseability scoring for document structure quality.
- Final ATS persisted as:

`final_ats_score = text_ats_prediction * 0.85 + backend_format_score * 0.15`

- Fallback when only plain text is available:

`final_ats_score = text_ats_prediction`

### POST /api/auth/google
Supports both Google Sign-In styles:

1) **ID token flow** (frontend obtains Google `id_token` and sends it directly)

```http
POST /api/auth/google
Content-Type: application/json
```

```json
{ "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6..." }
```

2) **Authorization code flow** (frontend sends `authorizationCode` + `redirectUri`)

```json
{
  "authorizationCode": "4/0AQSTgQH...",
  "redirectUri": "http://localhost:3000/auth/google/callback"
}
```

Response (same as normal login):
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

---

## API Reference

---

### 1. User Profile & Dashboard — `/api/users`

#### GET /api/users/me
Returns the authenticated user's full profile and live dashboard statistics.

```http
GET /api/users/me
Authorization: Bearer <token>
```

**Response:**
```json
{
  "userId": 1,
  "email": "user@example.com",
  "name": "John Doe",
  "role": "USER",
  "phone": "+91 9876543210",
  "location": "Chennai, India",
  "bio": "Full-stack developer passionate about AI",
  "avatarUrl": "https://example.com/avatar.jpg",
  "linkedinUrl": "https://linkedin.com/in/johndoe",
  "githubUrl": "https://github.com/johndoe",
  "websiteUrl": "https://johndoe.dev",
  "createdAt": "2026-03-01T10:00:00",
  "updatedAt": "2026-03-09T12:00:00",
  "totalResumes": 5,
  "bestScore": 82,
  "averageScore": 71.4,
  "lastUploadedAt": "2026-03-09T11:30:00"
}
```

**Dashboard stat fields:**
| Field | Type | Description |
|-------|------|-------------|
| `totalResumes` | `number` | Total resumes uploaded |
| `bestScore` | `number \| null` | Highest `overallScore` across all resumes |
| `averageScore` | `number \| null` | Average `overallScore` (1 decimal place) |
| `lastUploadedAt` | `string \| null` | ISO timestamp of most recent upload |

---

#### PATCH /api/users/me
Updates profile fields. All fields are **optional** — only non-null fields are changed.  
Returns the full updated `UserProfileResponse`.

```http
PATCH /api/users/me
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "name": "John Doe",
  "phone": "+91 9876543210",
  "location": "Chennai, India",
  "bio": "Full-stack developer passionate about AI",
  "linkedinUrl": "https://linkedin.com/in/johndoe",
  "githubUrl": "https://github.com/johndoe",
  "websiteUrl": "https://johndoe.dev"
}
```
Response: same shape as `GET /api/users/me`

---

#### POST /api/users/me/avatar
Upload a profile photo. Stored in Azure Blob Storage under `avatars/user-{id}/`.  
Automatically sets `avatarUrl` on the user record. Returns the updated profile.

```http
POST /api/users/me/avatar
Authorization: Bearer <token>
Content-Type: multipart/form-data

file=<image>
```

**Accepted types:** `image/jpeg`, `image/png`, `image/webp`, `image/gif`  
**Max size:** 5 MB

**Response:** same shape as `GET /api/users/me` with `avatarUrl` populated.

**Frontend usage:**
```typescript
const formData = new FormData();
formData.append('file', selectedFile);   // File from <input type="file" accept="image/*">

const res = await fetch('http://localhost:8080/api/users/me/avatar', {
  method: 'POST',
  headers: { Authorization: `Bearer ${token}` },
  body: formData,
});
const updatedProfile = await res.json();

// Display
<img src={updatedProfile.avatarUrl} alt="Profile" />
```

**Error responses:**
```json
{ "message": "Invalid file type. Allowed: JPEG, PNG, WEBP, GIF" }
{ "message": "Avatar file must be under 5 MB" }
```

---

### 2. Resumes — `/api/resumes`

#### POST /api/resumes/upload
Uploads a resume file. If `jobDescription` is provided, ML analysis runs automatically.

```http
POST /api/resumes/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data

file=<pdf_or_docx>
jobDescription=<optional text>
```

**Upload flow:**
1. File → Azure Blob Storage → SAS URL generated (1-year expiry)
2. Text extracted via Apache Tika → saved as `extractedText`
3. If `jobDescription` provided:
   - Calls `/analyze` → stores ATS score, skills, role, word quality
   - Calls `/analyze-enhanced` → stores confidence, interpretation, industry
4. `ResumeScore` saved to DB

**Response:**
```json
{
  "resumeId": 1,
  "fileName": "resume.pdf",
  "blobUrl": "https://<account>.blob.core.windows.net/resumes/user-1/resume-abc.pdf?sv=...&sig=...",
  "extractedText": "John Doe\nSoftware Engineer\n5 years experience in Python...",
  "uploadedAt": "2026-03-09T12:00:00",
  "score": {
    "overallScore": 76,
    "atsScore": 68,
    "skillScore": 80,
    "experienceScore": 70,
    "predictedRole": "Software Engineer",
    "missingSkills": ["kubernetes", "terraform"],
    "skillsFound": ["python", "docker", "aws", "react"],
    "recommendedKeywords": ["kubernetes", "ci/cd", "microservices"],
    "feedback": [
      "Add missing skills: kubernetes, terraform",
      "Quantify achievements with numbers (%, $, x improvement)",
      "Strengthen action verbs: use architected, orchestrated"
    ],
    "professionalismScore": 82.5,
    "wordQualityScore": 78,
    "weakWordsFound": 1,
    "weakVerbsFound": 0,
    "genericPhrasesFound": 0,
    "wordQualityImprovements": ["Replace 'helped' with 'facilitated' or 'enabled'"],
    "confidence": 85.2,
    "interpretation": "High confidence - Good match. Resume meets most requirements with minor gaps.",
    "detectedIndustry": "Software Engineering",
    "industryScore": 78.5
  }
}
```

> **Note:** `score` is `null` if no `jobDescription` was provided.

---

#### GET /api/resumes
Returns all resumes for the authenticated user.

```http
GET /api/resumes
Authorization: Bearer <token>
```

Response: array of the same shape as upload response above.

---

#### GET /api/resumes/{id}
Returns a single resume by ID (must belong to the authenticated user).

```http
GET /api/resumes/{id}
Authorization: Bearer <token>
```

Response: same shape as upload response.

> **Displaying the resume in the frontend:**
> ```js
> // Open PDF in new tab
> window.open(resume.blobUrl, '_blank');
>
> // Embed inline
> <iframe src={resume.blobUrl} width="100%" height="800px" />
>
> // Show extracted text
> <pre>{resume.extractedText}</pre>
> ```

---

### 3. ML Proxy — `/api/ml`

All endpoints proxy directly to the Python ML microservice.  
All require `Authorization: Bearer <token>`.

---

#### GET /api/ml/health
Check if the ML service is running.

```http
GET /api/ml/health
Authorization: Bearer <token>
```
```json
{ "status": "healthy", "skills_loaded": 217 }
```

---

#### GET /api/ml/industries
List all 9 available industry scoring profiles.

```http
GET /api/ml/industries
Authorization: Bearer <token>
```
```json
{
  "total_industries": 9,
  "industries": [
    {
      "key": "software_engineering",
      "name": "Software Engineering",
      "key_skills_count": 18,
      "top_skills": ["python", "java", "javascript", "react", "docker"],
      "scoring_weights": {
        "technical_skills": 0.40,
        "experience": 0.25,
        "projects": 0.20,
        "education": 0.10,
        "certifications": 0.05
      }
    }
  ]
}
```

**Available industry keys:**
`software_engineering` · `data_science` · `devops` · `cybersecurity` · `frontend` · `backend` · `cloud_architecture` · `product_management`

---

#### GET /api/ml/stats
Get ML service version, capabilities, and loaded model info.

```http
GET /api/ml/stats
Authorization: Bearer <token>
```
```json
{
  "service_version": "2.0-enhanced",
  "skills_loaded": 217,
  "industries_supported": 9,
  "capabilities": [
    "Enhanced ML scoring with confidence metrics",
    "Industry-specific scoring (8+ industries)",
    "Batch processing with parallelization",
    "Resume comparison and ranking"
  ],
  "models": {
    "embeddings": "sentence-transformers",
    "nlp": "spaCy",
    "scoring": "enhanced_ml_v2"
  }
}
```

---

#### POST /api/ml/analyze *(v1.0)*
Core resume analysis — ATS score, skills, role prediction, word quality.

```http
POST /api/ml/analyze
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{ "resume_text": "...", "job_description": "..." }
```

**Response:**
```json
{
  "overallScore": 48.5,
  "semanticScore": 50.0,
  "skillCoverage": 60.0,
  "experienceScore": 30,
  "predictedRole": "AI Engineer",
  "missingSkills": ["Docker", "Kubernetes"],
  "skillsFound": ["Python", "React", "SQL", "Git", "Machine Learning"],
  "recommendedKeywords": ["Docker", "Kubernetes", "leadership"],
  "feedback": [
    "Add these high-impact keywords: Docker, Kubernetes",
    "Strengthen action verbs. Use: architected, streamlined, orchestrated",
    "Quantify metrics. Include: %, x improvement, $M revenue"
  ],
  "professionalism_score": 72.5,
  "word_quality_analysis": {
    "word_quality_score": 75,
    "weak_words_found": 2,
    "weak_verbs_found": 1,
    "generic_phrases_found": 0,
    "improvements": [
      "Replace 'cheap' with cost-effective or budget-friendly",
      "Replace 'helped' with empowered or facilitated"
    ]
  }
}
```

---

#### POST /api/ml/word-quality *(v1.0)*
Fast, rule-based word quality check. No job description needed.

```http
POST /api/ml/word-quality
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{ "resume_text": "I worked on cheap solutions and helped the team..." }
```

**Response:**
```json
{
  "professionalism_score": 45.2,
  "word_quality_analysis": {
    "word_quality_score": 42,
    "weak_words_found": 2,
    "weak_verbs_found": 2,
    "generic_phrases_found": 1,
    "improvements": [
      "Replace 'cheap' with cost-effective, budget-friendly, or optimized",
      "Replace 'worked on' with engineered, architected, or developed",
      "Replace 'helped' with enabled, empowered, or facilitated"
    ]
  },
  "status": "analyzed"
}
```

---

#### POST /api/ml/rank *(v1.0)*
Rank multiple resumes by ATS score.

```http
POST /api/ml/rank
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "resumes": [
    { "text": "Resume 1 content..." },
    { "text": "Resume 2 content..." }
  ],
  "job_description": "Senior ML Engineer..."
}
```

**Response:**
```json
{
  "ranked": [
    { "index": 0, "score": 62.5, "role": "ML Engineer" },
    { "index": 1, "score": 48.3, "role": "Data Scientist" }
  ]
}
```

---

#### POST /api/ml/analyze-enhanced *(v2.0)*
Advanced scoring with confidence metrics, component breakdown, and industry analysis.  
> **This is also called automatically on every resume upload (with job description).**

```http
POST /api/ml/analyze-enhanced
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{ "resume_text": "...", "job_description": "..." }
```

**Response:**
```json
{
  "status": "success",
  "final_score": 75.5,
  "confidence": 82.3,
  "interpretation": "High confidence - Good match. Resume meets most requirements with minor gaps.",
  "components": {
    "semantic": { "score": 68.5, "confidence": 75.0, "weight": 0.35 },
    "skills":   { "score": 80.2, "confidence": 88.5, "weight": 0.40 },
    "quality":  { "score": 72.5, "confidence": 85.0, "weight": 0.25 }
  },
  "recommendations": [
    "Add missing skills: docker, kubernetes",
    "Use more strong action verbs",
    "Add quantifiable metrics"
  ],
  "industry_analysis": {
    "best_fit_industry": "Software Engineering",
    "industry_score": 78.5,
    "confidence": 85.2,
    "skill_coverage": 75.0,
    "matching_skills": ["python", "docker", "aws"],
    "missing_key_skills": ["kubernetes", "terraform"],
    "recommended_certifications": ["AWS Certified", "Azure Certified"]
  },
  "model_version": "2.0-enhanced"
}
```

**Frontend TypeScript type:**
```typescript
interface EnhancedAnalysisResponse {
  status: string;
  final_score: number;
  confidence: number;
  interpretation: string;
  components: {
    semantic: { score: number; confidence: number; weight: number };
    skills:   { score: number; confidence: number; weight: number };
    quality:  { score: number; confidence: number; weight: number };
  };
  recommendations: string[];
  industry_analysis: {
    best_fit_industry: string;
    industry_score: number;
    confidence: number;
    skill_coverage: number;
    matching_skills: string[];
    missing_key_skills: string[];
    recommended_certifications: string[];
  };
  model_version: string;
}
```

---

#### POST /api/ml/analyze-ml *(v2.0)*
Deep ML/NLP analysis using **BERT embeddings + spaCy NER**. Context-aware weak word detection, verb strength, industry vocabulary matching.

```http
POST /api/ml/analyze-ml
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{ "resume_text": "...", "job_description": "..." }
```

**Response:**
```json
{
  "status": "analyzed",
  "ml_analysis": {
    "word_quality_score": 78.5,
    "professionalism_score": 85.2,
    "semantic_alignment": 72.3,
    "context_analysis": {
      "issues_found": 2,
      "details": [
        {
          "phrase": "worked on",
          "word": "worked",
          "replacement": "engineered",
          "reasoning": "Generic activity vs specific technical action",
          "severity": "medium"
        }
      ]
    },
    "vocabulary_richness": 65.4,
    "industry_alignment": {
      "primary_industry": "software_engineering",
      "match_score": 68.5,
      "all_industries": {
        "software_engineering": {
          "match_percentage": 68.5,
          "matched_terms": ["architected", "deployed", "optimized"],
          "missing_terms": ["containerized", "orchestrated", "scaled"]
        }
      }
    },
    "verb_strength": {
      "score": 72.0,
      "strong_verbs": 8,
      "weak_verbs": 2,
      "total_verbs": 15,
      "strong_verb_examples": ["architected", "delivered", "optimized"],
      "weak_verb_examples": ["helped", "worked"]
    },
    "quantification_score": 60,
    "text_features": {
      "word_count": 450,
      "sentence_count": 28,
      "avg_word_length": 5.2,
      "avg_sentence_length": 16.1,
      "unique_words": 320,
      "lexical_diversity": 0.71
    },
    "improvements": [
      "Replace 'worked on' with 'engineered' (Generic activity vs specific technical action)",
      "Add quantifiable metrics: Use numbers (%, $, x improvement) to show impact",
      "Add industry-specific terms: containerized, orchestrated, scaled"
    ]
  },
  "model_info": {
    "type": "Transformer-based (BERT embeddings) + spaCy NLP",
    "features": [
      "semantic_embeddings",
      "named_entity_recognition",
      "context_aware_detection",
      "vocabulary_richness_analysis",
      "verb_strength_ml_scoring",
      "quantification_detection",
      "industry_vocabulary_matching",
      "statistical_text_features"
    ]
  }
}
```

---

#### POST /api/ml/industry-score *(v2.0)*
Auto-detects the best-fit industry and returns scores across all 8+ profiles.

```http
POST /api/ml/industry-score
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{ "resume_text": "...", "job_description": "" }
```

**Response:**
```json
{
  "best_fit_industry": {
    "industry": "Software Engineering",
    "industry_score": 78.5,
    "confidence": 85.2,
    "skill_coverage": 75.0,
    "matching_skills": ["python", "docker", "aws"],
    "missing_key_skills": ["kubernetes", "terraform"],
    "recommended_certifications": ["AWS Certified", "Azure Certified"]
  },
  "all_industry_matches": [
    { "industry": "Software Engineering", "confidence": 85.2 },
    { "industry": "DevOps & SRE",         "confidence": 72.5 },
    { "industry": "Backend Development",  "confidence": 68.3 }
  ],
  "available_industries": [
    "software_engineering", "data_science", "devops",
    "cybersecurity", "frontend", "backend",
    "cloud_architecture", "product_management"
  ]
}
```

---

#### POST /api/ml/compare-resumes *(v2.0)*
Side-by-side comparison with skill overlap matrix, rankings, and best-overall recommendation.

```http
POST /api/ml/compare-resumes
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "resumes": ["Resume 1 text...", "Resume 2 text...", "Resume 3 text..."],
  "job_description": "Senior Software Engineer...",
  "names": ["Alice", "Bob", "Charlie"]
}
```

**Response:**
```json
{
  "summary": {
    "total_resumes": 3,
    "total_unique_skills": 45,
    "average_ats_score": 65.2,
    "ats_score_range": [45, 82]
  },
  "rankings": {
    "by_ats_score": [
      { "rank": 1, "name": "Alice", "score": 82 },
      { "rank": 2, "name": "Charlie", "score": 68 },
      { "rank": 3, "name": "Bob", "score": 45 }
    ],
    "by_skill_count": [...],
    "by_experience": [...]
  },
  "comparison_insights": [
    {
      "name": "Alice",
      "strengths": ["Strong ATS score", "Experienced (8 years)"],
      "weaknesses": ["Limited cloud skills"],
      "unique_skills": ["rust", "webassembly"]
    }
  ],
  "recommendation": {
    "best_overall": "Alice",
    "reason": "Highest ATS score (82) with 25 relevant skills"
  }
}
```

---

#### POST /api/ml/find-best-candidate *(v2.0)*
Find the optimal candidate with customizable scoring criteria weights.

```http
POST /api/ml/find-best-candidate
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "resumes": ["Resume 1...", "Resume 2..."],
  "job_description": "...",
  "criteria_weights": {
    "ats_match": 0.40,
    "experience": 0.25,
    "skills": 0.20,
    "completeness": 0.15
  }
}
```

**Response:**
```json
{
  "best_candidate_index": 0,
  "composite_score": 78.5,
  "score_breakdown": {
    "ats_match": 85.2,
    "experience": 72.5,
    "skills": 80.0,
    "completeness": 75.5
  },
  "all_candidates": [...],
  "key_differentiators": {
    "highest_ats": 85.2,
    "most_experienced": 82.0,
    "most_skills": 90.5
  }
}
```

---

#### POST /api/ml/batch-process *(v2.0)*
High-performance **parallel** processing for 100+ resumes.

```http
POST /api/ml/batch-process
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "resumes": [
    { "id": "R001", "text": "Resume 1..." },
    { "id": "R002", "text": "Resume 2..." }
  ],
  "job_description": "...",
  "include_detailed_analysis": false,
  "max_workers": 4
}
```

**Response:**
```json
{
  "status": "completed",
  "results": [
    {
      "resume_id": "R001",
      "ats_score": 75,
      "skills_found": ["python", "aws"],
      "skill_count": 15,
      "recommended_roles": ["Software Engineer"],
      "detected_industry": "software_engineering",
      "processing_time_ms": 125.3
    }
  ],
  "statistics": {
    "total_processed": 2,
    "failed": 0,
    "total_time_seconds": 0.3,
    "avg_processing_time_ms": 125.3,
    "throughput_per_second": 14.3,
    "top_performer": {
      "resume_id": "R001",
      "ats_score": 75,
      "primary_role": "Software Engineer"
    }
  }
}
```

**Throughput benchmarks:**
| Workers | 100 resumes | Throughput |
|---------|-------------|-----------|
| 1 (sequential) | ~18s | ~6/sec |
| 4 workers | ~5s | ~20/sec |
| 8 workers | ~2.5s | ~40/sec |

---

#### POST /api/ml/smart-rank *(v2.0)*
Rank resumes by a custom criteria field.

```http
POST /api/ml/smart-rank
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "resumes": [
    { "id": "R1", "text": "..." },
    { "id": "R2", "text": "..." }
  ],
  "job_description": "...",
  "ranking_criteria": "enhanced_score",
  "max_workers": 4
}
```

`ranking_criteria` options: `"ats_score"` · `"enhanced_score"` · `"industry_score"`

**Response:**
```json
{
  "status": "ranked",
  "ranking_criteria": "enhanced_score",
  "ranked_results": [
    {
      "rank": 1,
      "resume_id": "R1",
      "ats_score": 75,
      "enhanced_score": 82.5,
      "confidence": 85.0
    }
  ],
  "insights": {
    "winner": {
      "resume_id": "R1",
      "score": 82.5,
      "confidence": 85.0,
      "strengths": ["ML Engineer", "Data Scientist"]
    }
  }
}
```

---

#### POST /api/ml/filter-resumes *(v2.0)*
Filter candidates by score thresholds, required skills, industry, and confidence.

```http
POST /api/ml/filter-resumes
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "resumes": [
    { "id": "R1", "text": "..." },
    { "id": "R2", "text": "..." }
  ],
  "job_description": "...",
  "filters": {
    "min_ats_score": 60,
    "required_skills": ["python", "aws", "docker"],
    "industries": ["software_engineering", "data_science"],
    "min_confidence": 70
  },
  "max_workers": 4
}
```

**Response:**
```json
{
  "status": "filtered",
  "passed_count": 1,
  "rejected_count": 1,
  "passed_resumes": [
    { "resume_id": "R1", "ats_score": 75, "skills_found": ["python", "aws", "docker"] }
  ],
  "rejected_resumes": [
    {
      "resume_id": "R2",
      "ats_score": 45,
      "rejection_reasons": [
        "ATS score 45 below threshold 60",
        "Missing required skills: docker"
      ]
    }
  ]
}
```

---

## TypeScript Types (Frontend Reference)

```typescript
// ── Auth ──────────────────────────────────────────────────────────────────────

interface RegisterRequest {
  email: string;
  password: string;
  name: string;
}

interface LoginResponse {
  token: string;
}

// ── User / Dashboard ─────────────────────────────────────────────────────────

interface UserProfileResponse {
  userId: number;
  email: string;
  name: string | null;
  role: string;
  phone: string | null;
  location: string | null;
  bio: string | null;
  avatarUrl: string | null;
  linkedinUrl: string | null;
  githubUrl: string | null;
  websiteUrl: string | null;
  createdAt: string;       // ISO datetime
  updatedAt: string | null;
  // Dashboard stats
  totalResumes: number;
  bestScore: number | null;
  averageScore: number | null;
  lastUploadedAt: string | null;
}

interface UserUpdateRequest {
  name?: string;
  phone?: string;
  location?: string;
  bio?: string;
  avatarUrl?: string;
  linkedinUrl?: string;
  githubUrl?: string;
  websiteUrl?: string;
}

// ── Resumes ───────────────────────────────────────────────────────────────────

interface ResumeScoreResponse {
  overallScore: number;
  atsScore: number;
  skillScore: number;
  experienceScore: number;
  predictedRole: string;
  missingSkills: string[];
  skillsFound: string[];
  recommendedKeywords: string[];
  feedback: string[];
  professionalismScore: number;
  wordQualityScore: number;
  weakWordsFound: number;
  weakVerbsFound: number;
  genericPhrasesFound: number;
  wordQualityImprovements: string[];
  // v2.0 fields (null if no job description was provided on upload)
  confidence: number | null;
  interpretation: string | null;
  detectedIndustry: string | null;
  industryScore: number | null;
}

interface ResumeResponse {
  resumeId: number;
  fileName: string;
  blobUrl: string;
  extractedText: string;    // Full resume text extracted by Tika
  uploadedAt: string;       // ISO datetime
  score: ResumeScoreResponse | null;
}

// ── ML On-Demand ──────────────────────────────────────────────────────────────

interface MlAnalyzeRequest {
  resume_text: string;
  job_description: string;
}

interface EnhancedAnalysisResponse {
  status: string;
  final_score: number;
  confidence: number;
  interpretation: string;
  components: {
    semantic: { score: number; confidence: number; weight: number };
    skills:   { score: number; confidence: number; weight: number };
    quality:  { score: number; confidence: number; weight: number };
  };
  recommendations: string[];
  industry_analysis: {
    best_fit_industry: string;
    industry_score: number;
    confidence: number;
    skill_coverage: number;
    matching_skills: string[];
    missing_key_skills: string[];
    recommended_certifications: string[];
  };
  model_version: string;
}
```

---

## Which ML Endpoint to Use?

| Use Case | Endpoint |
|----------|----------|
| Resume upload scoring (auto) | `/analyze` + `/analyze-enhanced` — called by backend automatically |
| Show score/skills/role on dashboard | Use `resume.score` from `/api/resumes/{id}` |
| Quick word quality feedback | `POST /api/ml/word-quality` |
| Run fresh enhanced analysis on demand | `POST /api/ml/analyze-enhanced` |
| Deep NLP / context-aware suggestions | `POST /api/ml/analyze-ml` |
| Detect best industry for a resume | `POST /api/ml/industry-score` |
| Compare candidates side-by-side | `POST /api/ml/compare-resumes` |
| Find best candidate from a pool | `POST /api/ml/find-best-candidate` |
| Process 100+ resumes fast | `POST /api/ml/batch-process` |
| Rank pool by custom criteria | `POST /api/ml/smart-rank` |
| Filter pool by requirements | `POST /api/ml/filter-resumes` |

---

## Database Schema

### `users`
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK | Auto |
| email | VARCHAR(100) UNIQUE | |
| password | VARCHAR | BCrypt |
| role | VARCHAR(50) | `"USER"` |
| name | VARCHAR(100) | |
| phone | VARCHAR(20) | |
| location | VARCHAR(100) | |
| bio | TEXT | |
| avatar_url | VARCHAR(500) | |
| linkedin_url | VARCHAR(300) | |
| github_url | VARCHAR(300) | |
| website_url | VARCHAR(300) | |
| created_at | TIMESTAMP | Immutable |
| updated_at | TIMESTAMP | Set on PATCH |

### `resumes`
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK | Auto |
| user_id | BIGINT FK | → users.id |
| file_name | VARCHAR | |
| blob_url | TEXT | Azure SAS URL |
| extracted_text | TEXT | Tika output |
| uploaded_at | TIMESTAMP | |

### `resume_scores`
| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK | Auto |
| resume_id | BIGINT FK UNIQUE | → resumes.id |
| overall_score | INT | 0-100 |
| ats_score | INT | Semantic match |
| skill_score | INT | Skill coverage % |
| experience_score | INT | Level alignment |
| job_role | VARCHAR(100) | Predicted role |
| missing_skills | TEXT | Comma-separated |
| skills_found | TEXT | Comma-separated |
| recommended_keywords | TEXT | Comma-separated |
| feedback | TEXT | `\|\|` separated |
| professionalism_score | DOUBLE | |
| word_quality_score | INT | |
| weak_words_found | INT | |
| weak_verbs_found | INT | |
| generic_phrases_found | INT | |
| word_quality_improvements | TEXT | `\|\|` separated |
| confidence | DOUBLE | v2.0 |
| interpretation | VARCHAR(500) | v2.0 |
| detected_industry | VARCHAR(100) | v2.0 |
| industry_score | DOUBLE | v2.0 |
| created_at | TIMESTAMP | |

> All columns are auto-created by `spring.jpa.hibernate.ddl-auto=update` on first startup.

---

## CORS

```
Allowed Origin:  http://localhost:3000
Allowed Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
Allow Credentials: true
```
Update `CorsConfig.java` for production deployment.

---

## Protected Routes Summary

| Path | Auth Required |
|------|:------------:|
| `POST /api/auth/register` | ❌ |
| `POST /api/auth/login` | ❌ |
| `GET /api/users/me` | ✅ JWT |
| `PATCH /api/users/me` | ✅ JWT |
| `POST /api/users/me/avatar` | ✅ JWT |
| `GET /api/resumes` | ✅ JWT |
| `GET /api/resumes/{id}` | ✅ JWT |
| `POST /api/resumes/upload` | ✅ JWT |
| `GET /api/ml/health` | ✅ JWT |
| `GET /api/ml/industries` | ✅ JWT |
| `GET /api/ml/stats` | ✅ JWT |
| `POST /api/ml/analyze` | ✅ JWT |
| `POST /api/ml/analyze-enhanced` | ✅ JWT |
| `POST /api/ml/analyze-ml` | ✅ JWT |
| `POST /api/ml/word-quality` | ✅ JWT |
| `POST /api/ml/industry-score` | ✅ JWT |
| `POST /api/ml/compare-resumes` | ✅ JWT |
| `POST /api/ml/find-best-candidate` | ✅ JWT |
| `POST /api/ml/batch-process` | ✅ JWT |
| `POST /api/ml/smart-rank` | ✅ JWT |
| `POST /api/ml/filter-resumes` | ✅ JWT |
| `POST /api/ml/rank` | ✅ JWT |

---

**Status**: Production-Ready ✅  
**Last Updated**: March 2026  
**Java**: 25 · **Spring Boot**: 4.0.2 · **ML Service**: v2.0-enhanced · **Backward Compatible**: v1.0 ✅
