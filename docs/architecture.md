
---

## 一、项目根目录结构

```
wasafe/                                    # 项目根目录
├── .gitignore                             # Git忽略配置
├── pom.xml                                # Maven父POM，版本与模块管理
├── README.md                              # 项目说明
├── context.md                             # AI协作上下文状态文件
├── docker-compose.yml                     # 一键启动所有服务与中间件
├── docs/                                  # 项目文档
│   ├── architecture.md                    # 架构设计文档
│   ├── api-specification.md               # 接口规范
│   ├── database-schema.sql                # 数据库建表SQL
│   └── deployment-guide.md                # 部署指南
│
├── wasafe-common/                         # 【必须】公共基础模块
│   ├── pom.xml
│   └── src/main/java/com/wasafe/common/
│
├── wasafe-api/                            # 【必须】Feign接口定义模块
│   ├── pom.xml
│   └── src/main/java/com/wasafe/api/
│
├── wasafe-gateway/                        # 【必须】API网关
│   ├── pom.xml
│   └── src/main/java/com/wasafe/gateway/
│
├── wasafe-auth/                           # 【必须】认证授权服务
│   ├── pom.xml
│   └── src/main/java/com/wasafe/auth/
│
├── wasafe-core/                           # 【必须】核心业务服务（MVP聚合服务）
│   ├── pom.xml
│   └── src/main/java/com/wasafe/core/
│
├── wasafe-executor/                       # 【必须】执行器节点
│   ├── pom.xml
│   └── src/main/java/com/wasafe/executor/
│
├── wasafe-market/                         # 【二期】插件市场服务
│   └── pom.xml
│
├── wasafe-lowcode/                        # 【三期】低代码服务
│   └── pom.xml
│
└── wasafe-frontend/                       # 【必须】前端项目（独立目录）
    ├── package.json
    ├── vite.config.ts
    └── src/
```

---

## 二、各模块内部详细包结构

### 1. `wasafe-common` —— 公共基础模块

```
wasafe-common/
├── pom.xml
└── src/main/java/com/wasafe/common/
    ├── constant/                          # 常量定义
    │   ├── RedisKeyPrefix.java            # Redis Key前缀
    │   ├── MQConstant.java                # RabbitMQ队列/交换机常量
    │   ├── ErrorCode.java                 # 统一错误码
    │   └── CommonConstant.java            # 通用常量
    │
    ├── enums/                             # 枚举类
    │   ├── TaskStatus.java                # PENDING, RUNNING, SUCCESS, FAILED, TIMEOUT
    │   ├── PluginStatus.java              # DRAFT, PUBLISHED, DEPRECATED
    │   ├── VisibilityEnum.java            # PRIVATE, TEAM, PUBLIC
    │   ├── ExecutorTypeEnum.java          # WASM, K8S_JOB
    │   └── OperationTypeEnum.java         # SELECT, INSERT, UPDATE, DELETE
    │
    ├── exception/                         # 全局异常定义
    │   ├── BusinessException.java         # 业务异常基类
    │   ├── PluginNotFoundException.java
    │   ├── RateLimitException.java
    │   ├── WasmExecutionException.java
    │   └── GlobalExceptionHandler.java    # 全局异常处理器（可被各服务继承）
    │
    ├── entity/                            # 共享数据库实体
    │   ├── BaseEntity.java                # 基础实体（id, createTime, updateTime）
    │   ├── User.java
    │   ├── Plugin.java
    │   ├── Capability.java
    │   └── ExecutionTask.java
    │
    ├── dto/                               # 跨服务共用DTO
    │   ├── Result.java                    # 统一响应包装
    │   ├── PageResult.java                # 分页响应
    │   ├── ExecutionRequest.java          # 执行请求
    │   ├── ExecutionResponse.java         # 执行响应（含taskId）
    │   ├── TaskResult.java                # 任务结果
    │   └── PluginVO.java                  # 插件视图对象
    │
    ├── utils/                             # 工具类
    │   ├── JsonUtils.java                 # Jackson封装
    │   ├── IdGenerator.java               # 雪花算法ID / UUID生成
    │   ├── DateUtils.java                 # 日期工具
    │   └── HashUtils.java                 # SHA256计算
    │
    └── config/                            # 通用配置（可选）
        └── JacksonConfig.java             # 全局Jackson配置
```

---

### 2. `wasafe-api` —— Feign接口定义模块

```
wasafe-api/
├── pom.xml
└── src/main/java/com/wasafe/api/
    ├── client/                            # Feign Client接口声明
    │   ├── AuthClient.java                # 调用 wasafe-auth 的接口
    │   ├── CoreClient.java                # 调用 wasafe-core 的接口（供执行器回调）
    │   └── ExecutorClient.java            # 调用 wasafe-executor 的接口（预留）
    │
    ├── dto/                               # 服务间调用专用DTO
    │   ├── request/
    │   │   ├── TokenVerifyRequest.java
    │   │   ├── CapabilityVerifyRequest.java
    │   │   └── TaskCallbackRequest.java   # 执行器回调核心服务的请求
    │   └── response/
    │       ├── TokenVerifyResponse.java
    │       ├── CapabilityVerifyResponse.java
    │       └── UserInfoResponse.java
    │
    └── fallback/                          # 降级实现
        ├── AuthClientFallback.java
        └── CoreClientFallback.java
```

---

### 3. `wasafe-gateway` —— API网关

```
wasafe-gateway/
├── pom.xml
└── src/main/java/com/wasafe/gateway/
    ├── WasafeGatewayApplication.java      # 启动类
    ├── config/                            # 网关配置
    │   ├── RouteConfig.java               # 路由配置（可用yaml替代）
    │   ├── CorsConfig.java                # 跨域配置
    │   └── SentinelGatewayConfig.java     # 网关限流配置
    ├── filter/                            # 自定义过滤器
    │   ├── AuthFilter.java                # 全局Token校验过滤器
    │   └── TraceFilter.java               # 链路追踪ID注入过滤器
    └── handler/                           # 异常处理
        └── GlobalExceptionHandler.java    # 网关层异常统一处理
```

**配置文件示例** (`application.yml`)：
```yaml
server:
  port: 8080

spring:
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
      routes:
        - id: wasafe-auth
          uri: lb://wasafe-auth
          predicates:
            - Path=/api/v1/auth/**
        - id: wasafe-core
          uri: lb://wasafe-core
          predicates:
            - Path=/api/v1/plugins/**, /api/v1/execute/**, /api/v1/users/**
```

---

### 4. `wasafe-auth` —— 认证授权服务

```
wasafe-auth/
├── pom.xml
└── src/main/java/com/wasafe/auth/
    ├── WasafeAuthApplication.java         # 启动类
    ├── controller/                        # REST API
    │   ├── AuthController.java            # Token签发/校验
    │   └── CapabilityController.java      # 能力令牌管理（内部调用）
    ├── service/                           # 业务逻辑
    │   ├── AuthService.java
    │   ├── CapabilityService.java
    │   └── impl/
    ├── mapper/                            # 数据访问层
    │   ├── UserMapper.java
    │   └── CapabilityMapper.java
    ├── config/                            # 配置类
    │   ├── SecurityConfig.java            # Spring Security配置（可选）
    │   └── RedisConfig.java
    ├── utils/                             # 服务内部工具
    │   ├── JwtUtils.java                  # JWT生成与解析
    │   └── PasswordEncoder.java
    └── model/                             # 服务内部模型（如不需要可省略）
        └── LoginRequest.java
```

---

### 5. `wasafe-core` —— 核心业务服务（MVP聚合服务）

```
wasafe-core/
├── pom.xml
└── src/main/java/com/wasafe/core/
    ├── WasafeCoreApplication.java         # 启动类（含@EnableFeignClients）
    ├── controller/                        # REST API
    │   ├── PluginController.java          # 插件管理
    │   ├── ExecutionController.java       # 任务执行与查询
    │   ├── UserController.java            # 用户管理（简化）
    │   └── AuditController.java           # 日志查询
    ├── service/                           # 业务逻辑
    │   ├── PluginService.java
    │   ├── ExecutionService.java
    │   ├── UserService.java
    │   ├── AuditService.java
    │   └── impl/
    ├── mapper/                            # MyBatis-Plus Mapper
    │   ├── PluginMapper.java
    │   ├── ExecutionTaskMapper.java
    │   └── UserMapper.java
    ├── mq/                                # RabbitMQ生产者
    │   ├── TaskProducer.java              # 发送执行任务到队列
    │   └── config/
    │       └── RabbitMQConfig.java
    ├── integration/                       # 外部服务集成
    │   ├── MinioTemplate.java             # MinIO操作封装
    │   └── EsClient.java                  # Elasticsearch操作封装
    ├── config/                            # 配置类
    │   ├── MybatisPlusConfig.java
    │   ├── RedisConfig.java
    │   └── ThreadPoolConfig.java
    ├── callback/                          # 供执行器回调的接口
    │   └── TaskCallbackController.java    # 接收执行器执行结果
    └── utils/                             # 服务内部工具
        └── CapabilityValidator.java       # 权限校验逻辑（调用auth服务）
```

**关键依赖说明**：
- 引入 `wasafe-common` 和 `wasafe-api`
- 引入 `spring-boot-starter-amqp` 用于RabbitMQ
- 引入 `minio` 客户端

---

### 6. `wasafe-executor` —— 执行器节点

```
wasafe-executor/
├── pom.xml
└── src/main/java/com/wasafe/executor/
    ├── WasafeExecutorApplication.java     # 启动类（纯消费者，无Web端口）
    ├── mq/                                # RabbitMQ消费者
    │   ├── TaskConsumer.java              # 核心消费逻辑
    │   └── config/
    │       └── RabbitMQConfig.java
    ├── wasm/                              # WebAssembly执行引擎封装
    │   ├── WasmExecutor.java              # Chicory运行时封装
    │   ├── HostFunctionProvider.java      # 宿主函数注册工厂
    │   ├── CapabilityValidator.java       # 运行时权限校验（调用auth服务）
    │   └── model/
    │       └── ExecutionContext.java      # 执行上下文（参数、配额等）
    ├── service/                           # 内部服务
    │   ├── ResultCallbackService.java     # 执行结果回调（HTTP调用core服务）
    │   └── MetricsService.java            # 执行指标收集（可选）
    ├── integration/                       # 外部服务集成
    │   ├── MinioClient.java               # 下载Wasm文件
    │   └── CoreFeignClient.java           # 注入wasafe-api中的CoreClient
    ├── config/                            # 配置类
    │   ├── ChicoryConfig.java             # Chicory运行时配置
    │   ├── ExecutorConfig.java            # 线程池、超时等配置
    │   └── RedisConfig.java
    └── utils/                             # 工具类
        └── WasmValidator.java             # Wasm文件静态扫描
```

**关键设计**：
- 无HTTP端口，仅作为RabbitMQ消费者运行
- 通过 `wasafe-api` 中的 `CoreClient` 回调核心服务上报结果
- 支持通过环境变量配置并发消费者数量

---

### 7. 前端项目 `wasafe-frontend/`

```
wasafe-frontend/
├── package.json
├── vite.config.ts
├── index.html
├── public/
│   └── favicon.ico
└── src/
    ├── main.tsx                           # 入口文件
    ├── App.tsx                            # 根组件
    ├── api/                               # API请求封装
    │   ├── request.ts                     # Axios实例配置
    │   ├── plugin.ts                      # 插件相关接口
    │   └── execution.ts                   # 执行相关接口
    ├── pages/                             # 页面组件
    │   ├── Dashboard/                     # 仪表盘
    │   ├── PluginManage/                  # 插件管理
    │   │   ├── PluginList.tsx
    │   │   ├── PluginDetail.tsx
    │   │   └── PluginCreate.tsx
    │   ├── Execution/                     # 任务执行
    │   │   ├── ExecutionHistory.tsx
    │   │   └── ExecutionDetail.tsx
    │   └── Capability/                    # 权限配置（简化）
    │       └── CapabilityConfig.tsx
    ├── components/                        # 公共组件
    │   ├── Layout/
    │   ├── JsonEditor/                    # JSON参数编辑器
    │   └── StatusTag/
    ├── types/                             # TypeScript类型定义
    │   ├── plugin.ts
    │   └── execution.ts
    ├── utils/                             # 工具函数
    │   └── format.ts
    └── styles/                            # 全局样式
        └── global.css
```

---

## 三、模块依赖关系与构建顺序

### 依赖关系图
```
wasafe-common ◄─── wasafe-api ◄─── wasafe-gateway
      ▲               ▲              (仅依赖common)
      │               │
      ├───────────────┴───────────────────┐
      │                                   │
wasafe-auth     wasafe-core    wasafe-executor   wasafe-market(二期)
 (common)       (common+api)   (common+api)      (common+api)
```

### Maven模块构建顺序
1. `wasafe-common`
2. `wasafe-api` （依赖common）
3. `wasafe-auth` （依赖common）
4. `wasafe-gateway` （依赖common）
5. `wasafe-core` （依赖common, api）
6. `wasafe-executor` （依赖common, api）

### 父POM关键配置
```xml
<modules>
    <module>wasafe-common</module>
    <module>wasafe-api</module>
    <module>wasafe-gateway</module>
    <module>wasafe-auth</module>
    <module>wasafe-core</module>
    <module>wasafe-executor</module>
    <!-- 二期 -->
    <!-- <module>wasafe-market</module> -->
    <!-- 三期 -->
    <!-- <module>wasafe-lowcode</module> -->
</modules>
```

---

## 四、配置文件分层与环境隔离

每个服务包含以下配置文件：
```
src/main/resources/
├── bootstrap.yml                         # Nacos配置引导（优先加载）
├── application.yml                       # 通用配置
├── application-dev.yml                   # 开发环境配置
└── application-prod.yml                  # 生产环境配置
```

**`bootstrap.yml` 示例**：
```yaml
spring:
  application:
    name: wasafe-core
  cloud:
    nacos:
      discovery:
        server-addr: ${NACOS_SERVER:localhost:8848}
        namespace: ${NACOS_NAMESPACE:dev}
      config:
        server-addr: ${NACOS_SERVER:localhost:8848}
        namespace: ${NACOS_NAMESPACE:dev}
        file-extension: yaml
```

---

## 五、Docker Compose 服务编排（简要）

```yaml
services:
  nacos: ...
  mysql: ...
  redis: ...
  rabbitmq: ...
  minio: ...
  elasticsearch: ...
  
  wasafe-auth:
    build: ./wasafe-auth
    depends_on: [nacos, mysql, redis]
    
  wasafe-core:
    build: ./wasafe-core
    depends_on: [nacos, mysql, redis, rabbitmq, minio]
    ports:
      - "8081:8081"
      
  wasafe-executor:
    build: ./wasafe-executor
    depends_on: [nacos, rabbitmq, redis, minio]
    deploy:
      replicas: 2   # 可扩展
    
  wasafe-gateway:
    build: ./wasafe-gateway
    depends_on: [nacos]
    ports:
      - "8080:8080"
      
  wasafe-frontend:
    build: ./wasafe-frontend
    ports:
      - "80:80"
```

---

## 六、架构师交付清单

| 交付物 | 状态 | 说明 |
|---|---|---|
| 项目根目录结构与父POM | ✅ | 可直接复制 |
| `wasafe-common` 完整包结构 | ✅ | 所有服务的基础 |
| `wasafe-api` Feign接口模块 | ✅ | 服务间调用契约 |
| 各微服务内部包结构 | ✅ | 含启动类、Controller、Service、Mapper |
| 配置文件分层规范 | ✅ | bootstrap + application-{profile} |
| Docker Compose 模板 | ✅ | 含所有中间件与服务 |
| 二期/三期模块预留 | ✅ | market、lowcode 目录占位 |

---

### 💎 一、 技术选型与版本锁定

生产环境稳定性的基石是版本锁定。基于兼容性、社区活跃度和长期支持（LTS）的综合考量，核心选型及推荐版本如下：

*   **核心框架 (Java 17+)**
    *   **Spring Boot**: 3.3.x (`3.3.0`)
    *   **Spring Cloud Alibaba**: 2023.x (`2023.0.3.4`)
*   **中间件 (Docker部署)**
    *   **Nacos**: `2.2.3` 稳定版
    *   **RabbitMQ**: `3.13-management` (LTS)
    *   **Redis**: `8.4-alpine` (Stable)
    *   **Elasticsearch**: `8.x` 稳定版 (`8.19.14`)
    *   **MinIO**: `RELEASE.2025-02-28T09-55-16Z` (Stable)
*   **特色组件**
    *   **Wasm运行时**: Chicory `1.6.1`
    *   **数据库**: MySQL `8.0` (LTS)
*   **前端生态**: React 18 + Vite 5 + Ant Design 5 + Axios

这套选型确保了微服务各组件间的高度兼容，能充分发挥技术栈的协同效应。

---

### 🗺️ 二、完整架构设计与实现

基于上述选型，完整的微服务架构全景图如下，它是我们后续讨论的基础蓝图。

```mermaid
graph TD
    subgraph “客户端层”
        A[React 前端应用]
    end

    subgraph “网关与安全层”
        B[“Spring Cloud Gateway<br/>(路由、限流、认证)”]
    end

    subgraph “业务服务层”
        C[wasafe-core<br/>核心服务]
        D[wasafe-market<br/>市场服务]
        E[wasafe-lowcode<br/>低代码服务]
    end

    subgraph “支撑服务层”
        F[wasafe-auth<br/>认证鉴权服务]
    end

    subgraph “执行与数据层”
        G[“wasafe-executor<br/>(执行器集群，可水平扩展)”]
        H[“中间件集群<br/>(Nacos, RabbitMQ, Redis, MySQL, MinIO, ES)”]
    end

    A -- “HTTP请求” --> B
    B -- “路由转发” --> C
    B -- “路由转发” --> D
    B -- “路由转发” --> E
    C -- “Token校验/权限验证” --> F
    D -- “Token校验/权限验证” --> F
    E -- “Token校验/权限验证” --> F
    C -- “投递任务” --> H
    G -- “消费任务” --> H
    C -- “服务发现/配置获取” --> H
    D -- “服务发现/配置获取” --> H
    E -- “服务发现/配置获取” --> H
    F -- “服务发现/配置获取” --> H
    G -- “服务发现/配置获取” --> H
    G -- “回调结果/状态” --> C
```

---

### 🔧 三、可维护性设计

为了降低长期的维护成本，我们需要从开发、运维到治理多个层面进行设计。

*   **配置与部署：环境一致性**
    *   **配置中心化**：使用 **Nacos** 实现配置统一管理，配合 `bootstrap.yml` 加载配置，并采用 `dev` / `prod` 的 `namespace` 进行环境隔离。
    *   **一键化部署**：为每个微服务编写 `Dockerfile`，并通过根目录的 `docker-compose.yml` 文件统一编排所有服务和中间件，实现一键启动。

*   **开发与运维：可观测性**
    *   **统一API文档**：使用 **SpringDoc (Swagger 3)** 生成统一的API文档。
    *   **日志与链路追踪**：使用 **Logback** 输出JSON格式日志，通过 **Filebeat** 收集至 **Elasticsearch**，由 **Kibana** 进行可视化。同时引入 **Micrometer Tracing** 实现分布式链路追踪。
    *   **健康检查**：所有服务暴露 `/actuator/health` 端点，供容器编排工具进行健康检查。

*   **服务治理：稳定性保障**
    *   **容错与限流**：集成 **Sentinel** 为网关和核心服务提供流量控制、熔断降级能力。
    *   **分布式事务**：对于跨服务的关键业务操作，使用 **Seata (AT模式)** 来保证数据的最终一致性。

---

### 🚀 四、可扩展性设计

好的架构应该能够优雅地应对业务增长，而非推倒重来。

*   **水平扩展：无状态与异步解耦**
    *   **执行器集群**：`wasafe-executor` 设计为**无状态服务**。任务通过 **RabbitMQ** 异步分发，当任务量增长时，可通过 `docker-compose up --scale wasafe-executor=3` 快速扩容。
    *   **网关与业务服务**：API网关和业务服务也是无状态的，可同理进行水平扩展。

*   **模块化与版本演进：预留接口与协议**
    *   **Feign接口隔离**：服务间的RPC调用通过独立的 `wasafe-api` 模块定义接口，实现调用方与实现方的解耦。
    *   **策略模式**：`wasafe-executor` 内部使用策略模式封装 `Chicory` 调用，未来可轻松扩展支持 `K8s Job` 等其他执行器。
    *   **API版本管理**：通过URL路径进行版本控制（如 `/api/v1/plugins` ），确保API升级不影响旧版客户端。

*   **存储层扩展：数据库与搜索引擎分离**
    *   **业务与搜索分离**：利用 **Canal** 监听MySQL `binlog`，将插件数据实时同步至 **Elasticsearch**。此设计将数据库的可靠事务能力与ES的强大搜索能力分离，为插件市场的复杂检索功能提供了基础。
    *   **读写分离**：未来可为MySQL配置读写分离，进一步提升并发处理能力。

---

### 💎 五、总结

这份技术架构方案，通过精确的版本选型锁定稳定性，通过配置中心、统一日志、链路追踪保障可维护性，通过无状态服务、消息队列、策略模式与数据分离预留了强大的可扩展性。
