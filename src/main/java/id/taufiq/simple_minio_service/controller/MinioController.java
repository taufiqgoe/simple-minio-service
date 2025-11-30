package id.taufiq.simple_minio_service.controller;

import id.taufiq.simple_minio_service.dto.MinioObjectResponse;
import id.taufiq.simple_minio_service.dto.PresignedUrlResponse;
import id.taufiq.simple_minio_service.dto.UploadResponse;
import id.taufiq.simple_minio_service.service.MinioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/minio")
public class MinioController {

    private final MinioService minioService;

    public MinioController(MinioService minioService) {
        this.minioService = minioService;
    }

    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> upload(
            @RequestParam("bucket") String bucket,
            @RequestParam("file") MultipartFile file) {
        String objectName = minioService.upload(bucket, file);
        return ResponseEntity.ok(new UploadResponse(bucket, objectName, "File uploaded successfully"));
    }

    @GetMapping("/objects")
    public ResponseEntity<List<MinioObjectResponse>> listObjects(@RequestParam("bucket") String bucket) {
        return ResponseEntity.ok(minioService.listObjects(bucket));
    }

    @GetMapping("/presigned")
    public ResponseEntity<PresignedUrlResponse> generatePresignedUrl(
            @RequestParam("bucket") String bucket,
            @RequestParam("object") String object,
            @RequestParam(value = "expirySeconds", defaultValue = "3600") int expirySeconds) {
        int safeExpiry = Math.max(1, expirySeconds);
        String url = minioService.getPresignedUrl(bucket, object, safeExpiry);
        return ResponseEntity.ok(new PresignedUrlResponse(bucket, object, url, safeExpiry));
    }
}
