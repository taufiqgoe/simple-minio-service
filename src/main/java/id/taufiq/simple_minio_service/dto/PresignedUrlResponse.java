package id.taufiq.simple_minio_service.dto;

public record PresignedUrlResponse(String bucket, String objectName, String url, int expirySeconds) {
}
