# Dubbo Study (Spring Boot)

一个基于 Spring Boot 的 Apache Dubbo 多模块示例工程，开箱即跑，覆盖 Dubbo 的核心亮点：

- 多协议发布：同一接口同时通过 `dubbo` 与 `tri`（HTTP/2）协议发布
- 版本/分组：`group=demo`、`version=1.0.0` 的服务治理维度
- 同步与异步调用：`CompletableFuture` 展示异步 RPC
- 负载均衡：两套 Provider，Consumer 端 `roundrobin` 观察调用分布（A/B 节点）
- 超时与重试：在 `@DubboReference` 上配置 `timeout` 和 `retries`
- 自定义 Filter：记录耗时与透传的附件（Attachment）
- Attachment 透传：在 Consumer 设置 `traceId`，Provider 侧读取
- Mock 降级：提供独立引用用于演示（默认不强制降级，需自行模拟故障）
- 泛化调用：使用 `GenericService` 调用 `OrderService`，无需本地实现类
- Zookeeper 注册中心：通过 `zookeeper://127.0.0.1:2181` 完成服务发现与治理；同时保留直连思路以便对比

## 结构

- `demo-api`：公共接口与模型
- `demo-provider-a`：Provider A（20880 / 50052）
- `demo-provider-b`：Provider B（20881 / 50053）
- `demo-consumer`：Consumer 提供 REST 接口（8090）

## 快速运行（使用 Zookeeper）

0. 安装并启动 Zookeeper（macOS）

```
brew install zookeeper
brew services start zookeeper
```

1. 构建工程

```
mvn -q -DskipTests package
```

2. 在三个终端分别启动：

```
# 终端1（Provider A）
mvn -pl demo-provider-a spring-boot:run

# 终端2（Provider B）
mvn -pl demo-provider-b spring-boot:run

# 终端3（Consumer）
mvn -pl demo-consumer spring-boot:run
```

3. 验证示例

```
# 同步调用（Dubbo 协议）
curl 'http://localhost:8090/api/hello/Alice'

# 同步调用（Tri 协议）
curl 'http://localhost:8090/api/hello/tri/Alice'

# 异步调用
curl 'http://localhost:8090/api/hello/async/Alice'

# 创建订单（强类型调用）
curl -X POST 'http://localhost:8090/api/order/create' \
  -H 'Content-Type: application/json' \
  -d '{"id":"1","item":"book","quantity":2}'

# 创建订单（泛化调用）
curl -X POST 'http://localhost:8090/api/order/generic' \
  -H 'Content-Type: application/json' \
  -d '{"id":"2","item":"pen","quantity":3}'

# 观察轮询负载均衡
curl 'http://localhost:8090/api/order/roundrobin?times=6'

# 标签演示（默认治理关闭，以下仅用于演示）
curl 'http://localhost:8090/api/hello/tag/blue/Alice'
curl 'http://localhost:8090/api/hello/tag/green/Alice'
curl 'http://localhost:8090/api/order/tag/blue'
curl 'http://localhost:8090/api/order/tag/green'

# 演示 Mock（提供独立引用）
curl 'http://localhost:8090/api/hello/mock/Alice'

## 治理演示（动态配置中心，可选）

通过 Consumer 提供的治理接口向 Zookeeper 写入规则，Dubbo 会实时感知并生效：

```

# 设置灰度比例（附件方式，不改服务端配置）：

curl -X POST 'http://localhost:8090/govern/gray/80'
curl 'http://localhost:8090/govern/gray/apply' # 返回 traceId 与本次选择的标签

# 发布应用级标签路由（示例：将 consumer 应用偏向 blue 标签）：

curl -X POST 'http://localhost:8090/govern/tag/app/consumer/blue'

# 发布应用级条件路由（示例按方法名匹配）：

curl -X POST 'http://localhost:8090/govern/condition/app/consumer'

# 发布服务级权重（示例，需要按实际 provider 地址修改）：

curl -X POST 'http://localhost:8090/govern/weight/service'

# 验证标签效果：

curl 'http://localhost:8090/api/hello/tag/blue/Alice'
curl 'http://localhost:8090/api/hello/tag/green/Alice'

```

> 说明：治理演示控制器位于 `demo-consumer/src/main/java/com/example/dubbodemo/consumer/GovernanceController.java`，包含详细注释。默认规则均为关闭状态（避免误伤主流程）。如需演示，请按步骤发布相应规则并在演示完成后通过 `disable` 接口关闭。
```

## 说明与建议

- `AccessLogFilter` 在 Consumer/Provider 两侧记录耗时并打印 `traceId`
- 使用 Zookeeper 注册中心（`dubbo.registry.address=zookeeper://127.0.0.1:2181`）；如需直连演示，可在 Consumer 的 `@DubboReference` 使用 `url` 并将各模块 `application.yml` 的 `registry.address` 改为 `N/A`
- 标签/条件路由默认关闭，避免影响基础负载均衡；治理演示仅在需要时开启
- Mock 演示通过独立引用实现，若需强制降级可在治理环节或 Provider 端临时注入故障（演示后请关闭）

> 代码中关键位置均附带简短中文注释，聚焦 Dubbo 相关点，便于学习与扩展
