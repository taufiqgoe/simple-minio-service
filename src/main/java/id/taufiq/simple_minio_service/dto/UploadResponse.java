package id.taufiq.simple_minio_service.dto;

public record UploadResponse(String bucket, String objectName, String message) {
}
