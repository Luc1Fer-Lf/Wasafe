## 1. 命名规范 (必须严格执行)

* Controller: `<span class="ne-text">{业务名}Controller</span>` (e.g., `<span class="ne-text">PluginController</span>`)
* Service: `<span class="ne-text">{业务名}Service</span>` & `<span class="ne-text">{业务名}ServiceImpl</span>`
* Mapper: `<span class="ne-text">{业务名}Mapper</span>`
* DTO: 请求用 `<span class="ne-text">{Action}{Object}Request</span>` (e.g., `<span class="ne-text">CreatePluginRequest</span>`)，响应用 `<span class="ne-text">{Object}VO</span>`

## 2. 注释规范

* 所有 public 方法必须包含 JavaDoc，描述清楚为什么要做 (Why)，而不仅仅是做了什么 (What)。
* 复杂业务逻辑块必须用 `<span class="ne-text">// 1. 校验权限 // 2. 构建参数</span>` 这种分步注释。

```java
/**
 * 创建插件并上传Wasm文件至MinIO
 * @param request 插件创建请求
 * @param file Wasm文件
 * @return 插件UUID
 * @throws BusinessException 若文件格式非.wasm或大小超限
 */
public String createPlugin(CreatePluginRequest request, MultipartFile file) {
    // 1. 文件安全性检查
    // 2. 存储元数据
    // 3. 异步上传文件
}
```

## 3. 错误处理规范

* 业务异常统一抛出`<span class="ne-text">throw new BusinessException(ErrorCode.PLUGIN_NOT_FOUND)</span>`。
* 严禁写 `<span class="ne-text">catch (Exception e) { e.printStackTrace(); return null; }</span>`。
* **必须记录日志：**`<span class="ne-text">log.error("执行插件失败, taskId: {}", taskId, e);</span>`
