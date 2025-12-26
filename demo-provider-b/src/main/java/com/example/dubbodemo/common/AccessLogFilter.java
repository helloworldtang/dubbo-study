package com.example.dubbodemo.common;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.*;

/**
 * 自定义Dubbo Filter：记录耗时与附件（Attachment）
 */
@Activate(group = {CommonConstants.PROVIDER, CommonConstants.CONSUMER})
public class AccessLogFilter implements Filter {
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        long start = System.currentTimeMillis();
        try {
            return invoker.invoke(invocation);
        } finally {
            long cost = System.currentTimeMillis() - start;
            String traceId = RpcContext.getClientAttachment().getAttachment("traceId");
            System.out.println("[DubboFilter] method=" + invocation.getMethodName() + ", cost=" + cost + "ms, traceId=" + traceId);
        }
    }
}

