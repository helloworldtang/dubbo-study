package com.example.dubbodemo.api;

/**
 * Dubbo接口：演示负载均衡、泛化调用等特性
 */
public interface OrderService {
    Order createOrder(Order order);
}

