package com.example.dubbodemo.consumer;

import com.example.dubbodemo.api.GreetingService;
import com.example.dubbodemo.api.Order;
import com.example.dubbodemo.api.OrderService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.service.GenericService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * REST入口：按接口分别演示Dubbo亮点
 */
@RestController
@RequestMapping("/api")
public class DemoController {

    // Dubbo协议引用：演示超时/重试/负载均衡/Mock降级
    @DubboReference(version = "1.0.0", group = "demo", retries = 2, timeout = 1000,
            loadbalance = "roundrobin")
    private GreetingService greetingServiceDubbo;

    @DubboReference(version = "1.0.0", group = "demo", retries = 2, timeout = 1000,
            loadbalance = "roundrobin", mock = "true")
    private GreetingService greetingServiceDubboMock;

    // Tri协议引用：演示双协议发布能力
    @DubboReference(protocol = "tri", version = "1.0.0", group = "demo", retries = 1, timeout = 1000,
            url = "tri://127.0.0.1:50052")
    private GreetingService greetingServiceTri;

    // 负载均衡演示（两个Provider）
    @DubboReference(version = "1.0.0", group = "demo", loadbalance = "roundrobin")
    private OrderService orderService;

    // 泛化调用：无需本地实现即可调用任意Dubbo接口
    @DubboReference(interfaceName = "com.example.dubbodemo.api.OrderService",
            version = "1.0.0", group = "demo", generic = true)
    private GenericService orderGeneric;

    @GetMapping("/hello/{name}")
    public String hello(@PathVariable String name) {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        return greetingServiceDubbo.sayHello(name);
    }

    @GetMapping("/hello/tri/{name}")
    public String helloTri(@PathVariable String name) {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        return greetingServiceTri.sayHello(name);
    }

    @GetMapping("/hello/async/{name}")
    public String helloAsync(@PathVariable String name) throws Exception {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        CompletableFuture<String> f = greetingServiceDubbo.sayHelloAsync(name);
        return f.get();
    }

    @PostMapping("/order/create")
    public Order create(@RequestBody Order order) {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        return orderService.createOrder(order);
    }

    @PostMapping("/order/generic")
    public Map<String, Object> createGeneric(@RequestBody Map<String, Object> body) {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        Object result = orderGeneric.$invoke("createOrder",
                new String[]{"com.example.dubbodemo.api.Order"},
                new Object[]{body});
        // 返回Map以便直接展示
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        return map;
    }

    @GetMapping("/order/roundrobin")
    public List<String> roundRobin(@RequestParam(defaultValue = "6") int times) {
        List<String> providers = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
            Order o = new Order("id" + i, "item" + i, 1, null);
            providers.add(orderService.createOrder(o).getProvider());
        }
        return providers;
    }

    @GetMapping("/order/tag/{tag}")
    public String orderByTag(@PathVariable String tag) {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        RpcContext.getClientAttachment().setAttachment("dubbo.tag", tag);
        Order o = new Order("t1", "tag-item", 1, null);
        return orderService.createOrder(o).getProvider();
    }

    @GetMapping("/hello/tag/{tag}/{name}")
    public String helloByTag(@PathVariable String tag, @PathVariable String name) {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        RpcContext.getClientAttachment().setAttachment("dubbo.tag", tag);
        return greetingServiceDubbo.sayHello(name);
    }

    @GetMapping("/hello/mock/{name}")
    public String helloMock(@PathVariable String name) {
        RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
        RpcContext.getClientAttachment().setAttachment("fail", "true");
        return greetingServiceDubboMock.sayHello(name);
    }

    @GetMapping("/hello/roundrobin")
    public List<String> helloRoundRobin(@RequestParam(defaultValue = "6") int times) {
        List<String> results = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            RpcContext.getClientAttachment().setAttachment("traceId", UUID.randomUUID().toString());
            results.add(greetingServiceDubbo.sayHello("rb-" + i));
        }
        return results;
    }
}
