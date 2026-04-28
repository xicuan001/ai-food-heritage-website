package com.example.aifoodheritage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@MapperScan("com.example.aifoodheritage.mapper")
@ConfigurationPropertiesScan("com.example.aifoodheritage.properties")
public class AiFoodHeritageApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiFoodHeritageApplication.class, args);
    }
}
