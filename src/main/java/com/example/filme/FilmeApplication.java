package com.example.filme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties(SocrataProperties.class)
public class FilmeApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmeApplication.class, args);
    }
}
