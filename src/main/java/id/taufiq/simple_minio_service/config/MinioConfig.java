package id.taufiq.simple_minio_service.config;

import io.minio.MinioClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class MinioConfig {

    private final String minioEndpoint;
    private final String accessKey;
    private final String secretKey;

    public MinioConfig(Environment environment) {
        this.minioEndpoint = environment.getRequiredProperty("minio.endpoint");
        this.accessKey = environment.getRequiredProperty("minio.accessKey");
        this.secretKey = environment.getRequiredProperty("minio.secretKey");
    }

    @Bean
    public MinioClient getMinioClient() {
        return MinioClient.builder()
                .endpoint(minioEndpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
