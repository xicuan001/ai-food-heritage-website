package com.example.aifoodheritage.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret = "ai-food-heritage-secret-key-1234567890";

    private Long expireHours = 24L;
}
