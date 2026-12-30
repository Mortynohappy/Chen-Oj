package com.chen.chenojbackendaiservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiConfig {

    private String apiKey;

    private String baseUrl;

    private String model;

    private Double temperature = 0.3;

    private Integer maxTokens = 4096;

    private Integer dailyLimit = 20;

    private Integer maxHistory = 10;

    private Integer maxCodeLength = 6000;
}