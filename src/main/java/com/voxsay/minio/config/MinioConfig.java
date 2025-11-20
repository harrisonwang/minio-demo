package com.voxsay.minio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * MinIO 配置类
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class MinioConfig {
    
    private final MinioProperties minioProperties;
    
    /**
     * 创建 MinioClient Bean
     */
    @Bean
    MinioClient minioClient() {
        log.info("初始化 MinIO 客户端，端点: {}", minioProperties.getEndpoint());
        
        return MinioClient.builder()
                .endpoint(minioProperties.getEndpoint())
                .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
                .build();
    }
}
