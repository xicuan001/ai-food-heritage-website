package com.example.aifoodheritage.config;

import com.example.aifoodheritage.interceptor.JwtAuthInterceptor;
import com.example.aifoodheritage.properties.FileStorageProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtAuthInterceptor jwtAuthInterceptor;

    private final FileStorageProperties fileStorageProperties;

    public WebMvcConfig(JwtAuthInterceptor jwtAuthInterceptor, FileStorageProperties fileStorageProperties) {
        this.jwtAuthInterceptor = jwtAuthInterceptor;
        this.fileStorageProperties = fileStorageProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/register",
                        "/api/auth/login",
                        "/api/category/list",
                        "/api/archive/list",
                        "/api/archive/detail/**",
                        "/api/shop/list",
                        "/api/shop/detail/**",
                        "/api/shop/map-points",
                        "/api/comment/list/**"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = fileStorageProperties.getUploadPath();
        String absolutePath = new File(uploadPath).getAbsolutePath() + File.separator;
        String accessPath = StringUtils.hasText(fileStorageProperties.getAccessPath())
                ? fileStorageProperties.getAccessPath()
                : "/uploads/**";
        registry.addResourceHandler(accessPath)
                .addResourceLocations("file:" + absolutePath);
    }
}
