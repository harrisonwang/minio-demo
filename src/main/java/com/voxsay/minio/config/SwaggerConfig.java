package com.voxsay.minio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MinIO S3 存储示例项目 API 文档")
                        .contact(new Contact().name("Harrison Wang").email("harrisonwang.dev@gmail.com"))
                        .version("1.0")
                        .description("这是一个基于 Spring Boot 3 + Springdoc 的测试项目")
                        .license(new License().name("MIT License").url("https://opensource.org/licenses/MIT")));
    }
}
