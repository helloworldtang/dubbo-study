package com.example.dubbodemo.api;

import java.util.concurrent.CompletableFuture;

/**
 * Dubbo Mock类：当远程调用失败时作为降级返回
 */
public class GreetingServiceMock implements GreetingService {
    @Override
    public String sayHello(String name) {
        return "[Mock] Hello, " + name + " (degraded)";
    }

    @Override
    public CompletableFuture<String> sayHelloAsync(String name) {
        return CompletableFuture.completedFuture("[Mock] Async Hello, " + name + " (degraded)");
    }
}

