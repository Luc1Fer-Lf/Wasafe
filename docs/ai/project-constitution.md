# Wasafe 项目宪法与开发边界

## 1. 技术栈铁律（禁止擅自变更）
- **JDK**: 17 (必须兼容 GraalVM Native Image 的反射配置)
- **Spring Boot**: 3.3.x
- **ORM**: MyBatis-Plus 3.5.x (禁止使用 JPA 或直接写 JDBC)
- **服务发现与配置**: Nacos 2.2.3 (禁止硬编码 IP)
- **Wasm 运行时**: Chicory 1.6.1 (禁止引入 wasmer-java 等其他运行时)

## 2. 架构约束（不可逾越的红线）
- **模块依赖**:
    - `common` 模块**禁止**依赖任何业务模块。
    - `api` 模块**只允许**定义 Feign 接口和 DTO，**禁止**包含业务逻辑。
    - 业务服务**禁止**直接调用其他服务的 Mapper，必须通过 Feign 接口。
- **数据库操作**:
    - **禁止**在 Service 层直接写 SQL 字符串，必须使用 MyBatis-Plus 的 LambdaQueryWrapper。
    - 所有表结构变更必须同步更新 `docs/database-schema.sql`。

## 3. 代码规范红线
- **禁止**使用 `System.out.println`，必须使用 `@Slf4j`。
- **禁止**返回 `Map` 作为接口返回值，必须定义明确的 `VO` 或 `DTO`。
- **强制**使用 `Result<T>` 统一包装 HTTP 响应。
- **强制**使用 `@Valid` 进行参数校验。

## 4.  行为边界
- **严禁**  自行决定增加未在需求中提及的第三方依赖（如 Apache Commons 可用，但不要引入 Guava 除非明确需要）。
- 遇到不确定的业务逻辑， 应输出 `// TODO: 需人工确认 - [描述]`，而不是瞎编逻辑。