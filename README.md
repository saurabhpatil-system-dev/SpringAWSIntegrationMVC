# AWS Spring Microservice

Spring Boot microservice with AWS integration (S3), REST samples, scheduler, and Docker packaging.

## Prerequisites
- Java 17+
- Maven 3.9+
- Docker (optional for container build)
- AWS account and credentials (for S3 features)

## Setup
You can provide AWS credentials via any of these methods:
- Environment variables: `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`, optional `AWS_SESSION_TOKEN`, and `AWS_REGION`.
- Spring properties: `aws.accessKeyId`, `aws.secretAccessKey`, optional `aws.sessionToken`, and `aws.region` (e.g., in `application-local.yml`).
- Default AWS chain: Shared credentials/config files or IAM role when running in AWS.

### Local profile example
Create `src/main/resources/application-local.yml` (already scaffolded) and set values:
```yaml
spring:
  config:
    activate:
      on-profile: local
aws:
  region: us-east-1
  accessKeyId: YOUR_ACCESS_KEY_ID
  secretAccessKey: YOUR_SECRET_ACCESS_KEY
# sessionToken: YOUR_SESSION_TOKEN
S3_BUCKET: your-bucket-name
```
Run with profile:
```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=local
# or
$env:SPRING_PROFILES_ACTIVE="local"; java -jar target/aws-spring-microservice-0.0.1-SNAPSHOT.jar
```

## Build
```powershell
mvn clean package
```

## Run (local)
```powershell
$env:AWS_REGION="us-east-1"; $env:S3_BUCKET="your-bucket-name"
java -jar target/aws-spring-microservice-0.0.1-SNAPSHOT.jar
```

REST endpoints:
- `GET /api/health`
- `GET /api/hello?name=World`
- `GET /api/s3/buckets`
- `POST /api/s3/upload` (multipart: `file`, optional `key`)
- `GET /api/s3/download?key=...`

Actuator:
- `GET /actuator/health`

## Docker
```powershell
# Build image
docker build -t aws-spring-microservice:latest .

# Run container
docker run --rm -p 8080:8080 `
  -e AWS_REGION=us-east-1 `
  -e AWS_ACCESS_KEY_ID=... `
  -e AWS_SECRET_ACCESS_KEY=... `
  -e AWS_SESSION_TOKEN=... `
  -e S3_BUCKET=your-bucket-name `
  aws-spring-microservice:latest
```

## Notes
- Credentials can also be provided via IAM role when running in AWS.
- For production, prefer AWS IAM roles over long-lived access keys.
