package com.example.dubbodemo.consumer;

import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.springframework.web.bind.annotation.*;

import java.util.Random;
import java.util.UUID;

/**
 * 治理演示控制器：通过 Dubbo 动态配置中心（Zookeeper）实时写入治理规则
 * 演示内容：条件路由、标签路由（灰度）、权重（模拟）、以及附件透传的灰度策略
 */
@RestController
@RequestMapping("/govern")
public class GovernanceController {

    private volatile int grayRatio = 50; // 灰度百分比（0~100），用于标签路由演示

    private DynamicConfiguration dc() {
        // 通过 Dubbo 应用环境获取动态配置中心句柄（Zookeeper 实现）
        return ApplicationModel.defaultModel().getModelEnvironment().getDynamicConfiguration().orElse(null);
    }

    /**
     * 设置灰度比例（基于附件 dubbo.tag 实现蓝/绿路由），不依赖服务端重启
     */
    @PostMapping("/gray/{ratio}")
    public String setGrayRatio(@PathVariable int ratio) {
        if (ratio < 0) ratio = 0; if (ratio > 100) ratio = 100;
        this.grayRatio = ratio;
        return "gray=" + this.grayRatio;
    }

    /**
     * 在当前线程设置标签附件；后续一次业务调用会根据比例选择 blue/green
     */
    @GetMapping("/gray/apply")
    public String applyGrayTag() {
        String traceId = UUID.randomUUID().toString();
        RpcContext.getClientAttachment().setAttachment("traceId", traceId);
        boolean useBlue = new Random().nextInt(100) < grayRatio;
        RpcContext.getClientAttachment().setAttachment("dubbo.tag", useBlue ? "blue" : "green");
        return "traceId=" + traceId + ", tag=" + (useBlue ? "blue" : "green");
    }

    /**
     * 发布应用级标签路由规则到动态配置中心（实时生效）
     * 说明：key=应用名.tag-router，group=dubbo，内容为YAML
     */
    @PostMapping("/tag/app/{app}/{prefer}")
    public String publishAppTagRule(@PathVariable String app, @PathVariable String prefer) {
        DynamicConfiguration cfg = dc();
        if (cfg == null) return "no dynamic config";
        String key = app + ".tag-router";
        String group = "dubbo";
        String yaml = "enabled: true\n" +
                "priority: 100\n" +
                "force: false\n" +
                "runtime: true\n" +
                "tags:\n" +
                "  - name: " + prefer + "\n" +
                "    addresses: []\n";
        cfg.publishConfig(key, group, yaml);
        return "published tag-router for app=" + app + ", prefer=" + prefer;
    }

    /**
     * 禁用应用级标签路由：将 enabled=false 写入对应应用的 tag-router
     */
    @PostMapping("/tag/disable/{app}")
    public String disableAppTagRule(@PathVariable String app) {
        DynamicConfiguration cfg = dc();
        if (cfg == null) return "no dynamic config";
        String key = app + ".tag-router";
        String group = "dubbo";
        String yaml = "enabled: false\npriority: 100\nforce: false\nruntime: true\ntags: []\n";
        cfg.publishConfig(key, group, yaml);
        return "disabled tag-router for app=" + app;
    }

    /**
     * 发布应用级条件路由：示例按方法名进行匹配（仅示例说明）
     * 说明：key=应用名.condition-router，group=dubbo，内容为YAML
     */
    @PostMapping("/condition/app/{app}")
    public String publishAppConditionRule(@PathVariable String app) {
        DynamicConfiguration cfg = dc();
        if (cfg == null) return "no dynamic config";
        String key = app + ".condition-router";
        String group = "dubbo";
        String yaml = "enabled: true\n" +
                "priority: 100\n" +
                "force: false\n" +
                "conditions:\n" +
                "  - 'method=sayHello => tag=blue'\n" +
                "  - 'method=createOrder => tag=green'\n";
        cfg.publishConfig(key, group, yaml);
        return "published condition-router for app=" + app;
    }

    /**
     * 禁用应用级条件路由：将 enabled=false 写入对应应用的 condition-router
     */
    @PostMapping("/condition/disable/{app}")
    public String disableAppConditionRule(@PathVariable String app) {
        DynamicConfiguration cfg = dc();
        if (cfg == null) return "no dynamic config";
        String key = app + ".condition-router";
        String group = "dubbo";
        String yaml = "enabled: false\npriority: 100\nforce: false\nruntime: true\nconditions: []\n";
        cfg.publishConfig(key, group, yaml);
        return "disabled condition-router for app=" + app;
    }

    /**
     * 发布服务级权重（示例）：将接口的两个Provider权重调整（需按实际地址修改）
     * 说明：key=接口:版本:分组.configurators，group=dubbo，内容为JSON
     * 注意：实际地址请根据注册的提供者IP:端口填写
     */
    @PostMapping("/weight/service")
    public String publishServiceWeight() {
        DynamicConfiguration cfg = dc();
        if (cfg == null) return "no dynamic config";
        String iface = "com.example.dubbodemo.api.OrderService";
        String key = iface + ":1.0.0:demo.configurators";
        String group = "dubbo";
        String json = "[" +
                "{\"providerAddresses\":[\"10.203.169.4:20880\"],\"overrideConfigs\":{\"weight\":100}}," +
                "{\"providerAddresses\":[\"10.203.169.4:20881\"],\"overrideConfigs\":{\"weight\":10}}" +
                "]";
        cfg.publishConfig(key, group, json);
        return "published configurators for " + iface;
    }
}
