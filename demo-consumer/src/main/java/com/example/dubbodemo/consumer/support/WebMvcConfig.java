package com.example.dubbodemo.consumer.support;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final ConsumerTagInterceptor consumerTagInterceptor;

    @Autowired
    public WebMvcConfig(ConsumerTagInterceptor consumerTagInterceptor) {
        this.consumerTagInterceptor = consumerTagInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(consumerTagInterceptor).addPathPatterns("/**");
    }
}

