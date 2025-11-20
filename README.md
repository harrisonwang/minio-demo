# Spring Boot + MinIO S3 存储示例项目

这是一个集成 MinIO 对象存储的 Spring Boot 脚手架项目，支持文件上传、下载、删除等操作。项目演示了如何使用 MinIO Java Client SDK 对接兼容 S3 协议的存储服务（如 MinIO、AWS S3、华为云 OBS、阿里云 OSS 等）。

## 项目特性

- ✅ **Spring Boot 3.5.7**
- ✅ **MinIO Client 8.5.7**
- ✅ **OpenAPI 3 (Swagger)** 集成
- ✅ **安全配置**：支持 `.env` 文件配置敏感信息
- ✅ **双模式 API**：支持默认存储桶操作和指定存储桶操作
- ✅ **文件上传**：支持单个文件和批量上传
- ✅ **文件下载**：支持流式下载，自动处理文件名编码
- ✅ **文件管理**：支持文件删除、列表查询
- ✅ **预签名 URL**：自动生成临时访问链接
- ✅ **多存储桶支持**：灵活操作不同的存储桶

## 技术栈

- **Java**: 17
- **Framework**: Spring Boot 3.5.7
- **Storage Client**: MinIO Java Client 8.5.7
- **API Documentation**: SpringDoc OpenAPI 2.8.14
- **Utils**: Lombok, Apache Commons Lang3

## 快速开始

### 1. 启动 MinIO 服务

使用 Docker 快速启动 MinIO：

```bash
docker run -d \
  -p 9000:9000 \
  -p 9001:9001 \
  --name minio \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  minio/minio server /data --console-address ":9001"
```

- MinIO API 端口：9000
- MinIO 控制台：http://localhost:9001 (用户/密码：minioadmin/minioadmin)

### 2. 配置项目 (推荐)

项目支持使用 `.env` 文件管理配置，避免敏感信息硬编码。

1. 复制示例配置文件：
```bash
cp .env.example .env
```

2. 修改 `.env` 文件中的配置信息：

```properties
# MinIO 服务地址
MINIO_ENDPOINT=http://localhost:9000

# 访问密钥
MINIO_ACCESS_KEY=minioadmin
MINIO_SECRET_KEY=minioadmin

# 默认存储桶名称
MINIO_BUCKET_NAME=test-bucket
```

**使用华为 OBS/阿里云 OSS 配置示例：**

```properties
MINIO_ENDPOINT=https://obs.cn-north-4.myhuaweicloud.com
MINIO_ACCESS_KEY=your-access-key
MINIO_SECRET_KEY=your-secret-key
MINIO_BUCKET_NAME=your-bucket-name
```

### 3. 运行项目

```bash
mvn clean install
mvn spring-boot:run
```

- API 服务地址：http://localhost:8080
- Swagger UI 文档：http://localhost:8080/swagger-ui.html

## 项目结构

```
minio-demo/
├── src/
│   ├── main/
│   │   ├── java/com/voxsay/minio/
│   │   │   ├── config/           # 配置类
│   │   │   │   ├── MinioConfig.java
│   │   │   │   └── SwaggerConfig.java
│   │   │   ├── controller/       # 控制器
│   │   │   │   ├── BucketFileController.java      # 指定存储桶操作
│   │   │   │   ├── DefaultBucketFileController.java # 默认存储桶操作
│   │   │   │   └── FileController.java            # 控制器基类
│   │   │   ├── dto/             # 数据传输对象
│   │   │   │   └── FileInfo.java
│   │   │   ├── exception/       # 异常处理
│   │   │   │   ├── BusinessException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── service/         # 服务层
│   │   │   │   └── MinioService.java
│   │   │   └── MinioApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
├── .env                 # 环境变量配置文件 (需新建)
├── .env.example         # 环境变量示例文件
├── pom.xml
└── README.md
```

## 核心功能说明

项目提供了两套 API 接口，分别用于操作默认存储桶和指定存储桶。

### 1. 默认存储桶接口 (Default Bucket APIs)
基于 `.env` 或配置文件中 `MINIO_BUCKET_NAME` 指定的存储桶进行操作。

- `POST /s3/files` - 上传单文件
- `POST /s3/files/batch` - 批量上传文件
- `GET /s3/files` - 列出文件
- `GET /s3/files/{objectName}` - 下载文件
- `DELETE /s3/files/{objectName}` - 删除文件

### 2. 指定存储桶接口 (Bucket APIs)
在 URL 中指定存储桶名称进行操作。

- `POST /s3/buckets/{bucketName}/files` - 上传单文件到指定 bucket
- `POST /s3/buckets/{bucketName}/files/batch` - 批量上传到指定 bucket
- `GET /s3/buckets/{bucketName}/files` - 列出指定 bucket 的文件
- `GET /s3/buckets/{bucketName}/files/{objectName}` - 下载文件
- `DELETE /s3/buckets/{bucketName}/files/{objectName}` - 删除文件

### 文件命名规则

上传的文件会自动按日期分类存储，并使用 UUID 重命名以防止冲突：

```
{yyyy}/{MM}/{dd}/{uuid}{extension}
例如：2024/11/20/a1b2c3d4e5f6.jpg
```

### 兼容性说明

本项目使用 MinIO 客户端，完美兼容所有支持 S3 协议的云存储服务：

- ✅ MinIO
- ✅ 华为云 OBS
- ✅ 阿里云 OSS
- ✅ 腾讯云 COS
- ✅ Amazon S3

只需修改 `.env` 中的 `MINIO_ENDPOINT`、`MINIO_ACCESS_KEY` 和 `MINIO_SECRET_KEY` 即可。

## 注意事项

1. **安全配置**：请勿将包含真实密钥的 `.env` 文件提交到版本控制系统（`.gitignore` 中已默认排除）。
2. **文件名编码**：下载接口已处理中文文件名乱码问题（RFC 5987）。
3. **路径变量**：使用 `{*objectName}` 模式匹配多级目录的文件路径。
4. **文件大小**：默认限制 200MB，可在配置文件中修改。

## 许可证

MIT License
