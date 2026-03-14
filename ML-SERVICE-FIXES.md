# ML Service Connection Fixes - Summary

## Problem
The application was failing with connection refused errors when trying to reach the ML service at `localhost:8000`:
```
org.springframework.web.reactive.function.client.WebClientRequestException: 
finishConnect(..) failed with error(-111): Connection refused: localhost/127.0.0.1:8000
```

## Root Causes
1. **Hardcoded ML Service URL** - The ML service URL was hardcoded to `http://localhost:8000` in `MlClient.java`
2. **No Fallback Logic** - When the ML service was unavailable, the entire request failed
3. **Not Configurable** - No way to change the ML service URL without code changes

## Changes Made

### 1. **MlClient.java** (Major Refactor)
- ✅ Added configurable ML service URL via `@Value("${ml.service.url}")`
- ✅ Added configurable timeout via `@Value("${ml.service.timeout}")`
- ✅ Added feature flag via `@Value("${ml.service.enabled}")`
- ✅ Added comprehensive error handling for network failures
- ✅ Added graceful fallback that returns default scores
- ✅ Added proper logging for debugging
- ✅ Catches `WebClientRequestException` specifically for connection issues

### 2. **application.properties**
Added new configuration section:
```properties
ml.service.url=${ML_SERVICE_URL:http://localhost:8000}
ml.service.enabled=${ML_SERVICE_ENABLED:true}
ml.service.timeout=${ML_SERVICE_TIMEOUT:30}
```

### 3. **Created Documentation**
- **ML-SERVICE-CONFIG.md** - Complete configuration guide
- **.env.example** - Example environment variables

## Benefits

### ✅ For Development
- Can run the backend without the ML service using `ML_SERVICE_ENABLED=false`
- Easy to test resume upload flow locally

### ✅ For Production
- ML service URL can be changed via environment variables
- No deployment needed to change ML service endpoint
- Graceful degradation if ML service goes down
- Clear logging for monitoring and troubleshooting

### ✅ For Operations
- Can enable/disable ML analysis on the fly
- Can adjust timeout based on ML service performance
- Can easily point to different ML service instances (dev, staging, prod)

## Configuration

### Quick Start - No ML Service
```bash
export ML_SERVICE_ENABLED=false
mvn spring-boot:run
```

### Quick Start - Custom ML Service URL
```bash
export ML_SERVICE_URL=http://your-ml-service:8000
mvn spring-boot:run
```

### Docker/Kubernetes
```yaml
env:
  - name: ML_SERVICE_URL
    value: "http://ml-service:8000"
  - name: ML_SERVICE_ENABLED
    value: "true"
  - name: ML_SERVICE_TIMEOUT
    value: "30"
```

## Backward Compatibility
- ✅ No breaking changes to existing code
- ✅ Default behavior unchanged (tries ML service as before)
- ✅ But now gracefully handles failures instead of crashing

## Testing

### Test 1: ML service available
```bash
# Ensure ML service is running on localhost:8000
mvn spring-boot:run
# Upload resume - should get full scoring
```

### Test 2: ML service unavailable
```bash
# Stop the ML service
export ML_SERVICE_ENABLED=false
mvn spring-boot:run
# Upload resume - should succeed with default scores
```

### Test 3: Wrong ML service URL
```bash
export ML_SERVICE_URL=http://wrong-host:8000
mvn spring-boot:run
# Upload resume - should get connection error, then fallback to defaults
```

## Logging Output

### When ML Service Available
```
INFO  : Sending ML request to: http://localhost:8000
DEBUG : Resume length: 3811
```

### When ML Service Unavailable
```
ERROR : ML service unavailable at http://localhost:8000: Connection refused
WARN  : Returning default response as ML service is unreachable
INFO  : Returning default ML response with 0 scores
```

### When ML Service Disabled
```
WARN  : ML service is disabled. Returning default response.
```

## Files Modified
- `src/main/java/com/dk/resumeai/resumebackend/service/ml/MlClient.java` - Core changes
- `src/main/resources/application.properties` - Configuration added

## Files Created
- `ML-SERVICE-CONFIG.md` - Complete documentation
- `.env.example` - Example environment variables
- `ML-SERVICE-FIXES.md` - This file

## Next Steps (Optional)

### If you want further improvements:
1. **Add retry logic** - Retry failed requests with exponential backoff
2. **Circuit breaker pattern** - Automatically disable ML calls if service is repeatedly failing
3. **Async ML scoring** - Score resumes asynchronously to avoid blocking uploads
4. **ML service health check** - Periodic health checks to know service status
5. **Metrics** - Track ML service availability and response times

## Questions?
See `ML-SERVICE-CONFIG.md` for detailed configuration guide and troubleshooting.
