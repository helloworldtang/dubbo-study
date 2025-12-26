package com.example.dubbodemo.api;

import java.util.concurrent.CompletableFuture;

/**
 * Dubbo接口：演示同步与异步RPC、版本/分组等核心特性
 */
public interface GreetingService {
    /**
     * 同步RPC调用示例
     */
    String sayHello(String name);

    /**
     * 异步RPC调用示例（返回CompletableFuture）
     */
    CompletableFuture<String> sayHelloAsync(String name);
}

