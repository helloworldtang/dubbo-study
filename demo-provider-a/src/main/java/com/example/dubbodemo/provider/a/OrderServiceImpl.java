package com.example.dubbodemo.provider.a;

import com.example.dubbodemo.api.Order;
import com.example.dubbodemo.api.OrderService;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.rpc.RpcContext;

/**
 * Provider A：返回包含提供者标识，便于观察负载均衡分布
 */
@DubboService(group = "demo", version = "1.0.0")
public class OrderServiceImpl implements OrderService {
    @Override
    public Order createOrder(Order order) {
        String traceId = RpcContext.getServerAttachment().getAttachment("traceId");
        return new Order(order.getId(), order.getItem(), order.getQuantity(), "A" + (traceId != null ? ("#" + traceId) : ""));
    }
}

