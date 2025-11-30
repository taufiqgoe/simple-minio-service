package id.taufiq.simple_minio_service.service;

import id.taufiq.simple_minio_service.dto.MinioObjectResponse;
import io.minio.*;
import io.minio.http.Method;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class MinioService {

    private final MinioClient minioClient;
    private final int maxExpirySeconds;

    public MinioService(MinioClient minioClient, Environment environment) {
        this.minioClient = minioClient;
        this.maxExpirySeconds = Integer.parseInt(environment.getProperty("minio.presign.max-expiry-seconds", "604800"));
    }

    public String upload(String bucketName, MultipartFile file) {
        try {
            validateBucket(bucketName);
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("File must not be null or empty");
            }

            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }

            String objectName = Objects.requireNonNullElse(file.getOriginalFilename(), file.getName());
            if (!StringUtils.hasText(objectName)) {
                throw new IllegalArgumentException("Object name cannot be empty");
            }
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .contentType(file.getContentType())
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .build());
            return objectName;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to upload file to bucket " + bucketName, ex);
        }
    }

    public List<MinioObjectResponse> listObjects(String bucketName) {
        try {
            validateBucket(bucketName);
            ensureBucketExists(bucketName);
            List<MinioObjectResponse> objects = new ArrayList<>();
            minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).recursive(true).build())
                    .forEach(result -> {
                        try {
                            var item = result.get();
                            objects.add(new MinioObjectResponse(item.objectName(), item.size(), item.lastModified()));
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to parse object from MinIO response", e);
                        }
                    });
            return objects;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to list objects in bucket " + bucketName, ex);
        }
    }

    public String getPresignedUrl(String bucketName, String objectName, int expirySeconds) {
        try {
            validateBucket(bucketName);
            if (!StringUtils.hasText(objectName)) {
                throw new IllegalArgumentException("Object name must not be empty");
            }
            ensureBucketExists(bucketName);
            int safeExpiry = Math.min(Math.max(1, expirySeconds), maxExpirySeconds);
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry(safeExpiry)
                    .method(Method.GET)
                    .build());
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate presigned URL for " + objectName, ex);
        }
    }

    private void validateBucket(String bucketName) {
        if (!StringUtils.hasText(bucketName)) {
            throw new IllegalArgumentException("Bucket name must not be empty");
        }
    }

    private void ensureBucketExists(String bucketName) throws Exception {
        if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())) {
            throw new IllegalArgumentException("Bucket " + bucketName + " does not exist");
        }
    }
}
