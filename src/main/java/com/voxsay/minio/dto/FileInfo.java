package com.voxsay.minio.dto;

import java.io.InputStream;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件信息 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FileInfo {
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 对象名（在 MinIO 中的路径）
     */
    private String objectName;
    
    /**
     * 文件大小（字节）
     */
    private Long size;
    
    /**
     * 内容类型
     */
    private String contentType;
    
    /**
     * 访问 URL
     */
    private String url;
    
    /**
     * 上传时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;
    
    /**
     * 文件输入流
     */
    private InputStream inputStream;
}
