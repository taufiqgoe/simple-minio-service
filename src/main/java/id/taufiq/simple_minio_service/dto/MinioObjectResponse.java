package id.taufiq.simple_minio_service.dto;

import java.time.ZonedDateTime;

public record MinioObjectResponse(String name, long size, ZonedDateTime lastModified) {
}
