package com.example.dubbodemo.provider.a;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Provider A：暴露Dubbo与Tri双协议服务
 */
@SpringBootApplication
public class ProviderAApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProviderAApplication.class, args);
    }
}

