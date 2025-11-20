package com.voxsay.minio.service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.voxsay.minio.config.MinioProperties;
import com.voxsay.minio.dto.FileInfo;
import com.voxsay.minio.exception.BusinessException;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.Result;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.http.Method;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * MinIO 存储服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {
    
    private final MinioClient minioClient;
    private final MinioProperties minioProperties;    

    /**
     * 上传文件到指定存储桶
     */
    public FileInfo uploadFile(MultipartFile file, String bucketName) {
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = minioProperties.getBucketName();
        }
        
        // 验证文件
        validateFile(file);
        
        // 确保存储桶存在
        ensureBucketExists(bucketName);
        
        // 生成唯一的对象名
        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();
        String objectName = generateObjectName(originalFilename);
        
        // 上传文件
        try (InputStream inputStream = file.getInputStream()) {
            // 构建上传参数
            PutObjectArgs.Builder putObjectBuilder = PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(contentType);
           
            minioClient.putObject(putObjectBuilder.build());
            log.info("文件上传成功: bucket={}, object={}", bucketName, objectName);
        } catch (Exception e) {
            log.error("文件上传失败: bucket={}, object={}, fileName={}", bucketName, objectName, originalFilename, e);
            throw new BusinessException("FILE_UPLOAD_FAILED", "文件上传失败: " + e.getMessage(), e);
        }
        
        // 获取访问 URL（始终使用预签名 URL）
        String url = getFileUrl(bucketName, objectName);
        
        return FileInfo.builder()
                .fileName(originalFilename)
                .objectName(objectName)
                .size(file.getSize())
                .contentType(file.getContentType())
                .url(url)
                .uploadTime(LocalDateTime.now())
                .build();
    }
 
     /**
     * 批量上传文件到指定存储桶
     */
    public List<FileInfo> batchUploadFiles(MultipartFile[] files, String bucketName) {
        if (files == null || files.length == 0) {
            throw new BusinessException("FILES_EMPTY", "文件列表不能为空");
        }
        
        List<FileInfo> fileInfos = new ArrayList<>();
        
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                FileInfo fileInfo = uploadFile(file, bucketName);
                fileInfos.add(fileInfo);
            }
        }
        
        if (fileInfos.isEmpty()) {
            throw new BusinessException("NO_VALID_FILES", "没有有效的文件可以上传");
        }
        
        log.info("批量上传成功，共 {} 个文件", fileInfos.size());
        return fileInfos;
    }  

    /**
     * 列出存储桶中的所有对象
     */
    public List<FileInfo> listFiles(String bucketName) {
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = minioProperties.getBucketName();
        }
        
        List<FileInfo> fileInfos = new ArrayList<>();
        
        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucketName)
                            .recursive(true)
                            .build()
            );
            
            for (Result<Item> result : results) {
                Item item = result.get();
                String url = getFileUrl(bucketName, item.objectName());

                fileInfos.add(FileInfo.builder()
                        .objectName(item.objectName())
                        .size(item.size())
                        .url(url)
                        .uploadTime(item.lastModified().toLocalDateTime())
                        .build());
            }
        } catch (Exception e) {
            log.error("列出文件失败: bucket={}", bucketName, e);
            throw new BusinessException("LIST_FILES_FAILED", "列出文件失败: " + e.getMessage(), e);
        }
        
        log.info("列出文件成功: bucket={}, count={}", bucketName, fileInfos.size());
        return fileInfos;
    }
    
    /**
     * 删除文件
     */
    public void deleteFile(String bucketName, String objectName) {
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = minioProperties.getBucketName();
        }
        
        // 验证对象名
        validateObjectName(objectName);
        
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            log.info("文件删除成功: bucket={}, object={}", bucketName, objectName);
        } catch (Exception e) {
            log.error("文件删除失败: bucket={}, object={}", bucketName, objectName, e);
            throw new BusinessException("FILE_DELETE_FAILED", "文件删除失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 获取文件下载信息（包含元数据）
     */
    public FileInfo getFileDownloadInfo(String bucketName, String objectName) {
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = minioProperties.getBucketName();
        }
        
        // 验证对象名
        validateObjectName(objectName);
        
        try {
            // 先获取文件元数据
            StatObjectResponse statObject = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            
            // 获取文件输入流
            InputStream inputStream = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            log.info("获取文件输入流成功: bucket={}, object={}", bucketName, objectName);
            
            // 从对象名中提取文件名
            String fileName = objectName.substring(objectName.lastIndexOf("/") + 1);
            
            return FileInfo.builder()
                    .inputStream(inputStream)
                    .size(statObject.size())
                    .contentType(statObject.contentType() != null ? statObject.contentType() : "application/octet-stream")
                    .fileName(fileName)
                    .build();
        } catch (Exception e) {
            log.error("获取文件下载信息失败: bucket={}, object={}", bucketName, objectName, e);
            throw new BusinessException("FILE_DOWNLOAD_FAILED", "文件下载失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 验证对象名不为空
     */
    private void validateObjectName(String objectName) {
        if (StringUtils.isEmpty(objectName)) {
            throw new BusinessException("OBJECT_NAME_EMPTY", "对象名不能为空");
        }
    }
    
    /**
     * 确保存储桶存在，不存在则创建
     */
    public void ensureBucketExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
            
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build()
                );
                log.info("创建存储桶: {}", bucketName);
            }            
        } catch (Exception e) {
            log.error("确保存储桶存在失败: bucketName={}", bucketName, e);
            throw new BusinessException("BUCKET_OPERATION_FAILED", "存储桶操作失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("FILE_EMPTY", "文件不能为空");
        }
        
        if (file.getOriginalFilename() == null || file.getOriginalFilename().trim().isEmpty()) {
            throw new BusinessException("FILE_NAME_EMPTY", "文件名不能为空");
        }
    }

    /**
     * 获取文件访问 URL (预签名 URL)
     */
    public String getFileUrl(String bucketName, String objectName) {
        if (StringUtils.isEmpty(bucketName)) {
            bucketName = minioProperties.getBucketName();
        }
        
        validateObjectName(objectName);
        
        // 始终使用预签名 URL
        try {
            int expiryDays = minioProperties.getPresignedUrlExpiryDays();
            return getPresignedUrl(bucketName, objectName, expiryDays, TimeUnit.DAYS);
        } catch (Exception e) {
            log.error("获取预签名URL失败: bucket={}, object={}", bucketName, objectName, e);
            throw new BusinessException("URL_GENERATION_FAILED", "获取访问URL失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 获取预签名 URL（用于临时访问）
     */
    private String getPresignedUrl(String bucketName, String objectName, int duration, TimeUnit unit) throws Exception {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(objectName)
                        .expiry((int) unit.toSeconds(duration), TimeUnit.SECONDS)
                        .build()
        );
    }
  
    /**
     * 生成唯一的对象名
     */
    private String generateObjectName(String originalFilename) {
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String extension = "";
        
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        return datePath + "/" + uuid + extension;
    }
}
