# CloudDrive

CloudDrive is a Spring Boot REST API for user accounts and file storage in Amazon S3.

## Requirements

- Java 17
- MySQL with a `clouddrive` database
- AWS credentials configured through the AWS SDK default credentials provider
- Maven (or the included Maven wrapper)

## Configuration

Set these environment variables before starting the application:

- `DB_PASSWORD`: password for the MySQL `root` user
- `JWT_SECRET`: Base64-encoded signing key of at least 32 bytes

The S3 bucket name and AWS region are configured in the application source. Ensure the configured bucket exists and the AWS identity has the required access.

PowerShell example:

```powershell
$env:DB_PASSWORD = "your-database-password"
$env:JWT_SECRET = "<base64-encoded-32-byte-or-longer-key>"
.\mvnw.cmd spring-boot:run
```

Keep actual credentials out of source control. For local development, set them in your shell or a local environment file that is not committed.
