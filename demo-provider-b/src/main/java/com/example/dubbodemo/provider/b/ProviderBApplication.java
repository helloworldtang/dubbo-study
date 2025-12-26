package com.example.dubbodemo.provider.b;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Provider B：与A相同接口，用于演示负载均衡
 */
@SpringBootApplication
public class ProviderBApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProviderBApplication.class, args);
    }
}

