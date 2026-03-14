# ML Service Configuration Guide

## Overview
The resume backend now gracefully handles cases where the ML service is unavailable. If the ML service is not running or unreachable, the system will:
- Log a warning
- Return default scores (0.0 for numeric fields, empty lists for skills)
- Continue processing the resume upload normally

## Configuration

### Environment Variables
You can configure the ML service using the following environment variables:

| Variable | Default | Description |
|----------|---------|-------------|
| `ML_SERVICE_URL` | `http://localhost:8000` | Base URL of the ML service |
| `ML_SERVICE_ENABLED` | `true` | Enable/disable ML analysis (set to `false` to skip ML calls) |
| `ML_SERVICE_TIMEOUT` | `30` | Request timeout in seconds |

### Example Usage

#### Running locally with default settings (expects ML service on localhost:8000):
```bash
mvn spring-boot:run
```

#### Disabling ML service completely:
```bash
export ML_SERVICE_ENABLED=false
mvn spring-boot:run
```

#### Using a different ML service URL:
```bash
export ML_SERVICE_URL=http://ml-service.example.com:8000
mvn spring-boot:run
```

#### Docker compose example:
```yaml
services:
  resume-backend:
    environment:
      - ML_SERVICE_URL=http://ml-service:8000
      - ML_SERVICE_ENABLED=true
      - ML_SERVICE_TIMEOUT=30
```

## Behavior

### When ML Service is Available
- Resume text is sent to the ML service for analysis
- Scores and insights are saved to the database
- User receives complete scoring results

### When ML Service is Unavailable
- System logs: `"ML service unavailable at {url}: {error message}"`
- Default response is returned with:
  - `overallScore`: 0.0
  - `semanticScore`: 0.0
  - `skillCoverage`: 0.0
  - `experienceScore`: 0
  - `predictedRole`: "Unknown"
  - `missingSkills`: [] (empty list)
- Resume is saved normally with these default scores
- HTTP 200 response is returned (upload succeeds)

## Error Handling

The following errors are handled gracefully:

1. **Connection Refused** - ML service not running
2. **Connection Timeout** - ML service slow to respond
3. **HTTP Errors** - ML service returns 4xx or 5xx status
4. **Unexpected Errors** - Any other exception during ML analysis

All errors are logged but don't prevent resume upload.

## API Response Example

```json
{
  "id": 28,
  "fileName": "resume.pdf",
  "extractedText": "...",
  "blobUrl": "https://storage.azure.com/...",
  "score": {
    "overallScore": 0.0,
    "semanticScore": 0.0,
    "skillCoverage": 0.0,
    "experienceScore": 0,
    "predictedRole": "Unknown",
    "missingSkills": []
  },
  "uploadedAt": "2026-03-07T22:21:14"
}
```

## Troubleshooting

### Issue: Seeing "Connection refused" errors
**Solution**: 
1. Check if ML service is running on the configured URL
2. Verify `ML_SERVICE_URL` environment variable
3. Set `ML_SERVICE_ENABLED=false` to skip ML analysis temporarily

### Issue: Timeout errors
**Solution**:
1. Increase `ML_SERVICE_TIMEOUT` value
2. Check if ML service is responding slowly
3. Verify network connectivity to ML service

### Issue: Want to skip ML analysis entirely
**Solution**: Set `ML_SERVICE_ENABLED=false`

## Development

When developing locally without the ML service running:

```bash
export ML_SERVICE_ENABLED=false
mvn spring-boot:run
```

This will allow you to test resume uploads without needing the ML service.
