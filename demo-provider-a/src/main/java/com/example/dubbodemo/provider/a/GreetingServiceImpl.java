package com.example.dubbodemo.provider.a;

import com.example.dubbodemo.api.GreetingService;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.config.annotation.DubboService;

import java.util.concurrent.CompletableFuture;

/**
 * Provider A 的实现：展示读取Attachment、异步返回与故障触发
 */
@DubboService(group = "demo", version = "1.0.0", protocol = "dubbo,tri")
public class GreetingServiceImpl implements GreetingService {
    @Override
    public String sayHello(String name) {
        String traceId = RpcContext.getServerAttachment().getAttachment("traceId");
        return "[A] Hello, " + name + (traceId != null ? " (traceId=" + traceId + ")" : "");
    }

    @Override
    public CompletableFuture<String> sayHelloAsync(String name) {
        return CompletableFuture.supplyAsync(() -> "[A] Async Hello, " + name);
    }
}
