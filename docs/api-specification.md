
---

## Wasafe API 接口规范 v1.0

### 一、统一响应格式

所有 HTTP 接口 **必须** 使用以下统一响应结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {  },
  "timestamp": 1703001234567
}
```

#### 响应码规范

| code 范围 | 含义 | 示例 |
|---|---|---|
| 200 | 成功 | 查询成功、操作成功 |
| 400 | 客户端参数错误 | 缺少必填字段、格式错误 |
| 401 | 未认证 | Token 过期或无效 |
| 403 | 无权限 | 能力令牌校验失败 |
| 404 | 资源不存在 | 插件 ID 不存在 |
| 409 | 业务冲突 | 插件名称已存在 |
| 500 | 服务器内部错误 | Wasm 执行异常、数据库连接失败 |

#### 分页响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 100,
    "page": 1,
    "size": 10,
    "pages": 10,
    "records": [  ]
  }
}
```

---

### 二、URL 路径规范

遵循 RESTful 风格，资源名使用**复数名词**，版本号放在路径中。

| 模块 | 基础路径 | 示例 |
|---|---|---|
| 认证授权 | `/api/v1/auth` | `POST /api/v1/auth/login` |
| 插件管理 | `/api/v1/plugins` | `GET /api/v1/plugins/{pluginId}` |
| 任务执行 | `/api/v1/executions` | `POST /api/v1/executions` |
| 能力令牌 | `/api/v1/capabilities` | `GET /api/v1/capabilities/plugin/{pluginId}` |
| 插件市场（二期） | `/api/v1/market` | `GET /api/v1/market/plugins` |

#### HTTP 方法语义

| 方法 | 含义 | 示例 |
|---|---|---|
| `GET` | 查询资源 | `GET /api/v1/plugins` (列表) |
| `GET` | 查询单个资源 | `GET /api/v1/plugins/{pluginId}` |
| `POST` | 创建资源 | `POST /api/v1/plugins` |
| `PUT` | 全量更新 | `PUT /api/v1/plugins/{pluginId}` |
| `PATCH` | 部分更新 | `PATCH /api/v1/plugins/{pluginId}/status` |
| `DELETE` | 删除资源 | `DELETE /api/v1/plugins/{pluginId}` |

---

### 三、模块接口定义（MVP 核心）

#### 1. 认证授权服务 `wasafe-auth`

| 接口 | 方法 | 路径 | 说明 |
|---|---|---|---|
| 登录 | POST | `/api/v1/auth/login` | 返回 JWT Token |
| 登出 | POST | `/api/v1/auth/logout` | 使 Token 失效 |
| 校验 Token | POST | `/api/v1/auth/verify` | 内部调用，校验 Token 有效性 |
| 校验能力令牌 | POST | `/api/v1/auth/capability/verify` | 执行器调用，校验插件权限 |

**POST /api/v1/auth/login 请求示例**：
```json
{
  "username": "admin",
  "password": "admin123"
}
```
**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 7200
  }
}
```

---

#### 2. 核心服务 `wasafe-core` - 插件管理

| 接口 | 方法 | 路径 | 说明 |
|---|---|---|---|
| 创建插件元数据 | POST | `/api/v1/plugins` | 不包含文件上传 |
| 上传 Wasm 文件 | POST | `/api/v1/plugins/{pluginId}/upload` | multipart/form-data |
| 获取插件列表 | GET | `/api/v1/plugins` | 支持分页、按状态筛选 |
| 获取插件详情 | GET | `/api/v1/plugins/{pluginId}` | 包含能力令牌配置 |
| 更新插件信息 | PUT | `/api/v1/plugins/{pluginId}` | |
| 删除插件 | DELETE | `/api/v1/plugins/{pluginId}` | 级联删除文件、任务记录 |
| 发布插件 | PATCH | `/api/v1/plugins/{pluginId}/publish` | 状态改为 PUBLISHED |

**POST /api/v1/plugins 请求示例**：
```json
{
  "name": "销售数据清洗",
  "description": "清洗每日订单数据，计算GMV",
  "visibility": "PRIVATE",
  "timeoutSeconds": 30,
  "maxMemoryMb": 128,
  "inputSchema": {
    "type": "object",
    "properties": {
      "date": { "type": "string", "format": "date" }
    },
    "required": ["date"]
  }
}
```

---

#### 3. 核心服务 `wasafe-core` - 任务执行

| 接口 | 方法 | 路径 | 说明 |
|---|---|---|---|
| 提交执行任务 | POST | `/api/v1/executions` | 异步，立即返回 taskId |
| 查询任务状态 | GET | `/api/v1/executions/{taskId}` | |
| 查询任务结果 | GET | `/api/v1/executions/{taskId}/result` | |
| 获取执行历史 | GET | `/api/v1/executions` | 支持按插件、状态筛选 |
| 取消任务 | POST | `/api/v1/executions/{taskId}/cancel` | 仅 PENDING 状态可取消 |
| 内部回调 | POST | `/api/v1/internal/executions/callback` | 执行器调用，需内部 Token |

**POST /api/v1/executions 请求示例**：
```json
{
  "pluginId": "550e8400-e29b-41d4-a716-446655440000",
  "input": {
    "date": "2026-04-16"
  }
}
```
**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "taskId": "a1b2c3d4-e5f6-7890-1234-567890abcdef"
  }
}
```

---

#### 4. 核心服务 `wasafe-core` - 能力令牌管理

| 接口 | 方法 | 路径 | 说明 |
|---|---|---|---|
| 获取插件能力配置 | GET | `/api/v1/capabilities/plugin/{pluginId}` | |
| 更新能力配置 | PUT | `/api/v1/capabilities/{capabilityId}` | 管理员操作 |

---

### 四、Swagger / Knife4j 集成配置

#### 1. 父 POM 依赖管理

```xml
<dependency>
    <groupId>com.github.xiaoymin</groupId>
    <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
    <version>4.5.0</version>
</dependency>
```

#### 2. 各业务模块 `pom.xml` 添加依赖

```xml
<dependency>
    <groupId>com.github.xiaoymin</groupId>
    <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
</dependency>
```

#### 3. 统一 Swagger 配置类（放在 `wasafe-common` 或各模块独立）

```java
package com.wasafe.core.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wasafe Core API")
                        .version("1.0.0")
                        .description("Wasafe 核心服务 - 插件管理与任务执行")
                        .contact(new Contact()
                                .name("Wasafe Team")
                                .email("support@wasafe.local"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("BearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
```

#### 4. 配置文件 `application-dev.yml` 添加

```yaml
springdoc:
  api-docs:
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    tags-sorter: alpha
    operations-sorter: alpha

knife4j:
  enable: true
  setting:
    language: zh_cn
    enable-swagger-models: true
    enable-document-manage: true
```

#### 5. 访问地址

- **Knife4j 增强 UI**：`http://localhost:8082/doc.html`
- **原生 Swagger UI**：`http://localhost:8082/swagger-ui/index.html`
- **OpenAPI JSON**：`http://localhost:8082/v3/api-docs`

---

### 五、Controller 代码规范示例

```java
package com.wasafe.core.controller;

import com.wasafe.common.result.Result;
import com.wasafe.core.dto.PluginCreateRequest;
import com.wasafe.core.dto.PluginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/plugins")
@RequiredArgsConstructor
@Tag(name = "插件管理", description = "插件的创建、查询、更新、删除")
@SecurityRequirement(name = "BearerAuth")
public class PluginController {

    private final PluginService pluginService;

    @PostMapping
    @Operation(summary = "创建插件", description = "创建插件元数据，不包含文件上传")
    public Result<PluginVO> createPlugin(@Valid @RequestBody PluginCreateRequest request) {
        return Result.success(pluginService.createPlugin(request));
    }

    @GetMapping("/{pluginId}")
    @Operation(summary = "获取插件详情", description = "根据插件ID获取完整信息")
    public Result<PluginVO> getPlugin(
            @Parameter(description = "插件UUID", required = true)
            @PathVariable String pluginId) {
        return Result.success(pluginService.getPlugin(pluginId));
    }

    @DeleteMapping("/{pluginId}")
    @Operation(summary = "删除插件", description = "软删除插件，同时清理关联文件与任务记录")
    public Result<Void> deletePlugin(@PathVariable String pluginId) {
        pluginService.deletePlugin(pluginId);
        return Result.success(null);
    }
}
```

---

### 六、前后端协作注意事项

| 事项 | 规范 |
|---|---|
| 日期时间格式 | 统一使用 ISO 8601：`yyyy-MM-dd'T'HH:mm:ss.SSSZ` 或 `yyyy-MM-dd HH:mm:ss` |
| 空值处理 | JSON 中 `null` 字段正常返回，不省略 |
| 枚举值 | 统一使用大写字母加下划线，如 `PENDING`、`PUBLISHED` |
| 错误信息 | 业务异常返回 `message` 字段对用户友好，技术细节记录日志 |
| 分页参数 | 使用 `page`（从1开始）和 `size`（默认10，最大100） |

---

### 七、网关聚合文档（可选）

在 `wasafe-gateway` 中配置路由聚合，实现统一文档入口：

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: wasafe-auth-doc
          uri: lb://wasafe-auth
          predicates:
            - Path=/api/v1/auth/v3/api-docs
        - id: wasafe-core-doc
          uri: lb://wasafe-core
          predicates:
            - Path=/api/v1/plugins/v3/api-docs,/api/v1/executions/v3/api-docs
```

访问 `http://localhost:8080/doc.html` 即可查看所有服务的聚合 API 文档。

---
