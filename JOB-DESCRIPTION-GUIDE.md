# Resume Backend - API Usage Guide

## How to Upload Resume with Job Description

The log message you're seeing:
```
No job description provided, skipping ML analysis
```

This means you're uploading a resume **WITHOUT** the `jobDescription` parameter, so the ML scoring is being skipped.

---

## Solution: Add the `jobDescription` Parameter

### API Endpoint
```
POST /api/resumes/upload
```

### Required Parameters
- **file** (required): The resume file (PDF, DOC, DOCX)
- **jobDescription** (optional): Job description text for ML scoring ⬅️ **ADD THIS**

---

## How to Test with Different Tools

### Option 1: Using IntelliJ IDEA HTTP Client

1. Open the `API-TESTING.http` file in this project
2. Look for **Section 4: Upload Resume WITH Job Description**
3. Update the file path to your actual resume
4. Add your JWT token (get it from login)
5. Click the ▶️ play button next to the request

### Option 2: Using cURL (Windows CMD)

```cmd
curl -X POST http://localhost:8080/api/resumes/upload ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN" ^
  -F "file=@C:\path\to\resume.pdf" ^
  -F "jobDescription=We are seeking a Java developer with Spring Boot experience. Requirements: 3+ years Java, REST APIs, Spring Boot, MySQL, Azure cloud experience."
```

### Option 3: Using Postman

1. **Method**: POST
2. **URL**: `http://localhost:8080/api/resumes/upload`
3. **Headers**: 
   - Key: `Authorization`
   - Value: `Bearer YOUR_JWT_TOKEN`
4. **Body**: Select `form-data`
   - Row 1:
     - Key: `file`
     - Type: **File** (dropdown)
     - Value: Click "Select Files" and choose your resume
   - Row 2:
     - Key: `jobDescription`
     - Type: **Text** (dropdown)
     - Value: Paste your job description here ⬅️ **THIS IS WHAT YOU'RE MISSING**

### Option 4: Using PowerShell

```powershell
$headers = @{
    "Authorization" = "Bearer YOUR_JWT_TOKEN"
}

$form = @{
    file = Get-Item "C:\path\to\resume.pdf"
    jobDescription = "We are looking for a Java Backend Developer with Spring Boot experience..."
}

Invoke-RestMethod -Uri "http://localhost:8080/api/resumes/upload" -Method Post -Headers $headers -Form $form
```

---

## Example Job Description

```
We are seeking a talented Java Backend Developer to join our engineering team.

Requirements:
- 3+ years of experience with Java and Spring Boot
- Strong understanding of RESTful API design
- Experience with relational databases (MySQL, PostgreSQL)
- Knowledge of cloud platforms (Azure, AWS)
- Familiarity with Docker and containerization
- Experience with CI/CD pipelines

Nice to have:
- Microservices architecture experience
- Knowledge of message queues (RabbitMQ, Kafka)
- Experience with NoSQL databases
```

---

## What Happens When You Add Job Description?

✅ **With jobDescription**: 
- Resume is uploaded ✅
- Text is extracted ✅
- ML service analyzes the match ✅
- Score is calculated and saved ✅

❌ **Without jobDescription**:
- Resume is uploaded ✅
- Text is extracted ✅
- ML analysis is SKIPPED ❌
- No score is calculated ❌

---

## Quick Checklist

- [ ] I'm including the `file` parameter with my resume
- [ ] I'm including the `jobDescription` parameter with job description text ⬅️ **THIS**
- [ ] I'm sending the request as `multipart/form-data`
- [ ] I have a valid JWT token in the Authorization header
- [ ] My ML service is running and accessible

---

## Troubleshooting

**Still seeing "No job description provided"?**
- Check that you're sending `jobDescription` (not `job_description` or `description`)
- Ensure the value is not empty or just whitespace
- Verify it's sent as form-data, not JSON

**ML scoring fails?**
- Check if your ML service is running
- Verify the ML service URL in `application.properties`
- Check the logs for ML service connection errors
