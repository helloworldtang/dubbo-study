package com.example.dubbodemo.provider.b;

import com.example.dubbodemo.api.Order;
import com.example.dubbodemo.api.OrderService;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.rpc.RpcContext;

/**
 * Provider B：与A相同接口提供不同提供者标识
 */
@DubboService(group = "demo", version = "1.0.0")
public class OrderServiceImpl implements OrderService {
    @Override
    public Order createOrder(Order order) {
        String traceId = RpcContext.getServerAttachment().getAttachment("traceId");
        return new Order(order.getId(), order.getItem(), order.getQuantity(), "B" + (traceId != null ? ("#" + traceId) : ""));
    }
}

