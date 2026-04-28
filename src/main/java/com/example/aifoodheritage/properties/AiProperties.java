package com.example.aifoodheritage.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private Boolean mockEnabled = true;

    private String apiKey = "";

    private String apiUrl = "https://example.com/api/vision";

    private String model = "mock-food-model";
}
