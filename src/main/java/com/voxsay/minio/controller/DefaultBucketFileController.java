package com.voxsay.minio.controller;

import java.util.List;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.voxsay.minio.dto.FileInfo;
import com.voxsay.minio.service.MinioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 默认存储桶文件管理控制器
 */
@Slf4j
@RestController
@RequestMapping("${minio.base-path:/s3}")
@RequiredArgsConstructor
@Tag(name = "默认存储桶文件管理", description = "MinIO S3 默认存储桶文件存储管理接口")
public class DefaultBucketFileController extends FileController {

    private final MinioService minioService;

    @Operation(summary = "上传文件", description = "上传单个文件到默认存储桶")
    @PostMapping("/files")
    public ResponseEntity<FileInfo> uploadFile(
        @RequestParam MultipartFile file) {
        FileInfo fileInfo = minioService.uploadFile(file, null);
        return ResponseEntity.ok(fileInfo);
    }

    @Operation(summary = "批量上传文件", description = "批量上传多个文件到默认存储桶")
    @PostMapping("/files/batch")
    public ResponseEntity<List<FileInfo>> batchUploadFiles(
            @RequestParam MultipartFile[] files) {
        List<FileInfo> fileInfos = minioService.batchUploadFiles(files, null);
        return ResponseEntity.ok(fileInfos);
    }

    @Operation(summary = "列出文件", description = "获取默认存储桶中的所有文件列表")
    @GetMapping("/files")
    public ResponseEntity<List<FileInfo>> listFiles() {
        List<FileInfo> files = minioService.listFiles(null);
        return ResponseEntity.ok(files);
    }

    @Operation(summary = "下载文件", description = "根据对象名称下载默认存储桶中的文件")
    @GetMapping("/files/{*objectName}")
    public ResponseEntity<InputStreamResource> downloadFile(@PathVariable String objectName) {

        objectName = normalizePathVariable(objectName);
        FileInfo fileInfo = minioService.getFileDownloadInfo(null, objectName);

        HttpHeaders headers = new HttpHeaders();
        String encodedFileName = encodeFileName(fileInfo.getFileName());
        headers.set(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);
        headers.setContentType(MediaType.parseMediaType(fileInfo.getContentType()));
        headers.setContentLength(fileInfo.getSize());
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(new InputStreamResource(fileInfo.getInputStream()));
    }

    @Operation(summary = "删除文件", description = "根据对象名称删除默认存储桶中的文件")
    @DeleteMapping("/files/{*objectName}")
    public ResponseEntity<Void> deleteFile(@PathVariable String objectName) {

        objectName = normalizePathVariable(objectName);
        minioService.deleteFile(null, objectName);

        return ResponseEntity.noContent().build();
    }
}
