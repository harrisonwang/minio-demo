package com.voxsay.minio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * MinIO 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {
    
    /**
     * MinIO 服务端点
     */
    private String endpoint;
    
    /**
     * 访问密钥
     */
    private String accessKey;
    
    /**
     * 密钥
     */
    private String secretKey;
    
    /**
     * 默认存储桶名称
     */
    private String bucketName;
    
    /**
     * 预签名 URL 有效期（天）
     */
    private Integer presignedUrlExpiryDays = 7;

    /**
     * 基础路径
     */
    private String basePath = "/s3";
}
