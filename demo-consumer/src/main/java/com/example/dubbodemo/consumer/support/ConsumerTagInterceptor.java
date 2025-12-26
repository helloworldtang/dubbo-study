package com.example.dubbodemo.consumer.support;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.dubbo.rpc.RpcContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ConsumerTagInterceptor implements HandlerInterceptor {

    @Value("${demo.routing.default-tag:}")
    private String defaultTag;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String headerTag = request.getHeader("X-Dubbo-Tag");
        if (headerTag != null && !headerTag.isEmpty()) {
            RpcContext.getClientAttachment().setAttachment("dubbo.tag", headerTag);
        } else if (defaultTag != null && !defaultTag.isEmpty()) {
            RpcContext.getClientAttachment().setAttachment("dubbo.tag", defaultTag);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        RpcContext.getClientAttachment().removeAttachment("dubbo.tag");
    }
}

