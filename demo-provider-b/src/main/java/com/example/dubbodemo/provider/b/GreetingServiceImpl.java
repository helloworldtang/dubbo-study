package com.example.dubbodemo.provider.b;

import com.example.dubbodemo.api.GreetingService;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.config.annotation.DubboService;

import java.util.concurrent.CompletableFuture;

/**
 * Provider B 的实现：返回不同标识以便观察集群行为
 */
@DubboService(group = "demo", version = "1.0.0", protocol = "dubbo,tri")
public class GreetingServiceImpl implements GreetingService {
    @Override
    public String sayHello(String name) {
        String traceId = RpcContext.getServerAttachment().getAttachment("traceId");
        return "[B] Hello, " + name + (traceId != null ? " (traceId=" + traceId + ")" : "");
    }

    @Override
    public CompletableFuture<String> sayHelloAsync(String name) {
        return CompletableFuture.completedFuture("[B] Async Hello, " + name);
    }
}
