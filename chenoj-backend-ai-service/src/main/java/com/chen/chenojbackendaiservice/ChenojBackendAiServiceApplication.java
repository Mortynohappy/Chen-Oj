package com.chen.chenojbackendaiservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.chen.chenojbackendaiservice.client"})
@ComponentScan("com.chen")
public class ChenojBackendAiServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChenojBackendAiServiceApplication.class, args);
    }
}