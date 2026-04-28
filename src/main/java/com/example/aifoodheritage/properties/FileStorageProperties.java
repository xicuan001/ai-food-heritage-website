package com.example.aifoodheritage.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "file")
public class FileStorageProperties {

    private String uploadPath = "uploads";

    private String accessPath = "/uploads/**";

    private String accessPattern = "/uploads/";
}
