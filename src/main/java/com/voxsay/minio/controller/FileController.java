package com.voxsay.minio.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import lombok.extern.slf4j.Slf4j;

/**
 * 文件控制器基类
 */
@Slf4j
public abstract class FileController {
    
    /**
     * 规范化路径变量（移除 Spring MVC 添加的前导斜杠）
     * Spring MVC 的 {*objectName} 路径变量会保留前导斜杠，需要移除
     */
    protected String normalizePathVariable(String pathVariable) {
        return pathVariable != null && pathVariable.startsWith("/") 
                ? pathVariable.substring(1) 
                : pathVariable;
    }

    /**
     * 编码文件名，处理中文和特殊字符
     * 使用 URLEncoder 进行编码，符合 RFC 5987 标准
     */
    protected String encodeFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "download";
        }
        
        try {
            // 使用 URLEncoder 编码，符合 RFC 5987 标准
            return URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString())
                    .replace("+", "%20"); // 将 + 替换为 %20，更符合标准
        } catch (Exception e) {
            log.warn("文件名编码失败: {}", fileName, e);
            return fileName;
        }
    }
}
