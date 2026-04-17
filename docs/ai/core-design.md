# Wasafe 核心业务与数据流设计

## 1. 核心业务流程（ 必须背熟）
**场景：用户执行一个插件**
1. **API 网关**：拦截 `/api/execute` 请求，转发至 `wasafe-core`。
2. **wasafe-core**：
    - 校验插件是否存在，状态是否为 `PUBLISHED`。
    - 调用 `wasafe-auth` 校验 `Capability` (能力令牌)。
    - 生成 `task_uuid`，写入 MySQL (`execution_task` 表，状态=PENDING)。
    - 发送消息到 RabbitMQ (`wasafe.task.queue`)。
    - **立即返回** `task_uuid` 给前端。
3. **wasafe-executor**：
    - 监听 RabbitMQ，消费消息。
    - 从 MinIO 下载 `.wasm` 文件。
    - 调用 **Chicory** 执行，注入受限的宿主函数。
    - 执行完毕后，通过 Feign 调用 `wasafe-core` 的内部回调接口更新状态和结果。

## 2. 关键代码片段参考（ 生成模板）

### 统一的响应包装类 (Result.java)
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }
}
```

### 实体类基类 (BaseEntity.java)
```java
@Data
public abstract class BaseEntity {
    @TableId(type = IdType.ASSIGN_ID) // 使用雪花算法
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```