
---

## Wasafe 数据库设计文档 v1.0

### 一、设计原则与规范

| 原则 | 说明 |
|---|---|
| **命名规范** | 表名使用小写蛇形命名（`snake_case`），字段名同理；主键统一为 `id`；外键命名为 `{关联表名}_id` |
| **字符集** | 统一使用 `utf8mb4`，排序规则 `utf8mb4_unicode_ci` |
| **存储引擎** | 全部使用 `InnoDB`，支持事务与外键 |
| **必备字段** | 每张业务表包含 `created_at`、`updated_at`（由ORM或数据库自动维护） |
| **软删除** | 核心业务表使用 `deleted_at` 字段实现软删除，避免数据物理丢失 |
| **索引策略** | 外键字段默认建索引；高频查询字段建立联合索引；避免过度索引 |

---

### 二、ER图（核心实体关系）

```
┌─────────┐       ┌─────────────┐       ┌──────────────┐
│  user   │       │   plugin    │       │ capability   │
├─────────┤       ├─────────────┤       ├──────────────┤
│ id (PK) │◄──────│ owner_id(FK)│       │ plugin_id(FK)│
│ ...     │       │ ...         │◄──────│ (UNIQUE)     │
└─────────┘       └─────────────┘       └──────────────┘
       │                   │
       │                   │
       ▼                   ▼
┌──────────────┐   ┌───────────────┐
│execution_task│   │market_plugin  │ (二期)
├──────────────┤   ├───────────────┤
│plugin_id(FK) │   │ plugin_id(FK) │
│trigger_user_id(FK) │ publisher_id(FK)
└──────────────┘   └───────────────┘
       │
       ▼
┌──────────────┐
│ audit_log    │ (ES存储，MySQL仅作备份索引)
└──────────────┘
```

---

### 三、核心表结构（MVP必须）

#### 1. 用户表 `user`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | 用户ID |
| `username` | VARCHAR(64) | UNIQUE NOT NULL | - | 登录名 |
| `password_hash` | VARCHAR(128) | NOT NULL | - | 密码哈希（BCrypt） |
| `email` | VARCHAR(128) | | NULL | 邮箱 |
| `phone` | VARCHAR(20) | | NULL | 手机号 |
| `avatar_url` | VARCHAR(512) | | NULL | 头像URL |
| `dept_id` | BIGINT | FK → department.id | NULL | 所属部门 |
| `role` | VARCHAR(32) | NOT NULL | 'USER' | 角色：ADMIN / USER |
| `status` | TINYINT | NOT NULL | 1 | 1-正常 0-禁用 |
| `last_login_at` | DATETIME | | NULL | 最后登录时间 |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |
| `deleted_at` | DATETIME | | NULL | 软删除时间 |

**索引**：
- `uk_username` (username) UNIQUE
- `idx_email` (email)
- `idx_dept_id` (dept_id)
- `idx_status` (status)

---

#### 2. 部门表 `department`（简化组织架构）

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | 部门ID |
| `name` | VARCHAR(64) | NOT NULL | - | 部门名称 |
| `parent_id` | BIGINT | FK → department.id | 0 | 上级部门ID，0表示顶级 |
| `path` | VARCHAR(256) | | NULL | 路径，如 `/1/2/3`，便于递归查询 |
| `sort_order` | INT | NOT NULL | 0 | 排序 |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |

**索引**：
- `idx_parent_id` (parent_id)
- `idx_path` (path)

> **MVP简化**：若不需部门，可暂不建此表，`user.dept_id` 改为 `dept_name` 字符串。

---

#### 3. 插件表 `plugin`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | 内部主键 |
| `plugin_uuid` | VARCHAR(64) | UNIQUE NOT NULL | - | 对外唯一标识（UUID） |
| `name` | VARCHAR(128) | NOT NULL | - | 插件名称 |
| `description` | TEXT | | NULL | 描述 |
| `owner_id` | BIGINT | FK → user.id, NOT NULL | - | 创建者 |
| `visibility` | VARCHAR(16) | NOT NULL | 'PRIVATE' | PRIVATE / TEAM / PUBLIC |
| `wasm_file_path` | VARCHAR(512) | NOT NULL | - | MinIO存储路径 |
| `wasm_file_hash` | VARCHAR(128) | | NULL | SHA256哈希 |
| `wasm_file_size` | BIGINT | | NULL | 文件大小（字节） |
| `entry_function` | VARCHAR(64) | NOT NULL | 'execute' | Wasm导出函数名 |
| `input_schema` | JSON | | NULL | 输入参数JSON Schema，用于校验 |
| `executor_type` | VARCHAR(32) | NOT NULL | 'WASM' | WASM / K8S_JOB / HTTP |
| `timeout_seconds` | INT | NOT NULL | 30 | 执行超时（秒） |
| `max_memory_mb` | INT | NOT NULL | 128 | 内存上限（MB） |
| `version` | INT | NOT NULL | 1 | 版本号 |
| `status` | VARCHAR(16) | NOT NULL | 'DRAFT' | DRAFT / PUBLISHED / DEPRECATED |
| `tags` | JSON | | NULL | 标签数组，如 `["data","etl"]` |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |
| `deleted_at` | DATETIME | | NULL | 软删除 |

**索引**：
- `uk_plugin_uuid` (plugin_uuid) UNIQUE
- `idx_owner_id` (owner_id)
- `idx_status` (status)
- `idx_visibility` (visibility)
- `idx_created_at` (created_at)

---

#### 4. 能力令牌表 `capability`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | |
| `plugin_id` | BIGINT | FK → plugin.id, UNIQUE | - | 插件ID（一对一） |
| `allowed_tables` | JSON | | NULL | 数据库表权限，格式见下文 |
| `allowed_http_endpoints` | JSON | | NULL | HTTP接口白名单 |
| `allowed_commands` | JSON | | NULL | 允许执行的系统命令（预留） |
| `max_rows_per_query` | INT | NOT NULL | 1000 | 单次查询最大返回行 |
| `rate_limit_per_minute` | INT | NOT NULL | 60 | 每分钟最大调用次数 |
| `rate_limit_per_day` | INT | | NULL | 每日调用上限 |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |

**JSON 字段格式**：

**allowed_tables 示例**：

```
[
  {
    "database": "sales",
    "table": "orders",
    "operations": ["SELECT"]
  },
  {
    "database": "sales",
    "table": "products",
    "operations": ["SELECT", "INSERT"]
  }
]

## allowed_http_endpoints 示例
[
  {
    "url": "https://qyapi.weixin.qq.com/cgi-bin/webhook/send",
    "method": "POST",
    "headers": {"Content-Type": "application/json"}
  }
]
```

**索引**：
- `uk_plugin_id` (plugin_id) UNIQUE

---

#### 5. 执行任务表 `execution_task`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | |
| `task_uuid` | VARCHAR(64) | UNIQUE NOT NULL | - | 对外任务ID（UUID） |
| `plugin_id` | BIGINT | FK → plugin.id, NOT NULL | - | 执行的插件 |
| `plugin_version` | INT | NOT NULL | 1 | 执行时的插件版本快照 |
| `trigger_user_id` | BIGINT | FK → user.id, NOT NULL | - | 触发用户 |
| `input_params` | JSON | | NULL | 输入参数（敏感字段需脱敏后存储） |
| `input_params_hash` | VARCHAR(64) | | NULL | 参数哈希，用于去重/缓存 |
| `status` | VARCHAR(16) | NOT NULL | 'PENDING' | PENDING / RUNNING / SUCCESS / FAILED / TIMEOUT / CANCELLED |
| `executor_node` | VARCHAR(128) | | NULL | 执行节点标识（hostname或容器ID） |
| `priority` | TINYINT | NOT NULL | 5 | 优先级 1-10，数字越大优先级越高 |
| `started_at` | DATETIME | | NULL | 开始执行时间 |
| `finished_at` | DATETIME | | NULL | 结束时间 |
| `duration_ms` | INT | | NULL | 执行耗时（毫秒） |
| `result` | JSON | | NULL | 执行成功时的返回结果 |
| `result_size` | INT | | NULL | 结果大小（字节） |
| `error_code` | VARCHAR(32) | | NULL | 错误码 |
| `error_message` | TEXT | | NULL | 错误详情 |
| `error_stack` | TEXT | | NULL | 错误堆栈（可选） |
| `memory_used_mb` | INT | | NULL | 实际内存峰值（MB） |
| `fuel_consumed` | BIGINT | | NULL | Wasm指令消耗量 |
| `retry_count` | TINYINT | NOT NULL | 0 | 重试次数 |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |

**索引**：
- `uk_task_uuid` (task_uuid) UNIQUE
- `idx_plugin_id` (plugin_id)
- `idx_trigger_user_id` (trigger_user_id)
- `idx_status` (status)
- `idx_created_at` (created_at)
- `idx_plugin_status_created` (plugin_id, status, created_at) 联合索引，用于统计

---

### 四、二期扩展表（插件市场）

#### 6. 市场插件表 `market_plugin`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | |
| `plugin_id` | BIGINT | FK → plugin.id, UNIQUE | - | 原插件ID（一个插件只能发布一次） |
| `publisher_id` | BIGINT | FK → user.id, NOT NULL | - | 发布者 |
| `category` | VARCHAR(32) | NOT NULL | - | 分类：DATA / AI / OPS / REPORT / OTHER |
| `icon_url` | VARCHAR(512) | | NULL | 图标URL |
| `readme` | TEXT | | NULL | 使用说明（Markdown） |
| `changelog` | TEXT | | NULL | 更新日志 |
| `download_count` | INT | NOT NULL | 0 | 实例化次数（热度） |
| `rating_avg` | DECIMAL(2,1) | NOT NULL | 0.0 | 平均评分（1.0-5.0） |
| `rating_count` | INT | NOT NULL | 0 | 评分人数 |
| `status` | VARCHAR(16) | NOT NULL | 'PENDING' | PENDING / APPROVED / REJECTED / OFF_SHELF |
| `approved_by` | BIGINT | FK → user.id | NULL | 审批人 |
| `approved_at` | DATETIME | | NULL | 审批时间 |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |

**索引**：
- `uk_plugin_id` (plugin_id) UNIQUE
- `idx_publisher_id` (publisher_id)
- `idx_category` (category)
- `idx_status` (status)
- `idx_rating_avg` (rating_avg DESC)

---

#### 7. 插件评分表 `plugin_rating`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | |
| `market_plugin_id` | BIGINT | FK → market_plugin.id, NOT NULL | - | 市场插件ID |
| `user_id` | BIGINT | FK → user.id, NOT NULL | - | 评分用户 |
| `rating` | TINYINT | NOT NULL | - | 评分 1-5 |
| `comment` | TEXT | | NULL | 评价内容 |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |

**约束**：`UNIQUE KEY uk_market_user (market_plugin_id, user_id)` 一个用户对一个插件只能评分一次。

---

#### 8. 插件实例表 `plugin_instance`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | |
| `source_market_plugin_id` | BIGINT | FK → market_plugin.id, NOT NULL | - | 市场原插件 |
| `instance_plugin_id` | BIGINT | FK → plugin.id, UNIQUE | - | 复制生成的私有插件ID |
| `user_id` | BIGINT | FK → user.id, NOT NULL | - | 实例化用户 |
| `custom_config` | JSON | | NULL | 用户自定义配置（如数据源） |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |

**索引**：
- `idx_source_market` (source_market_plugin_id)
- `idx_user_id` (user_id)
- `uk_instance_plugin` (instance_plugin_id) UNIQUE

---

### 五、三期扩展表（低代码）

#### 9. 低代码页面表 `lowcode_page`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | |
| `page_uuid` | VARCHAR(64) | UNIQUE NOT NULL | - | 对外页面ID |
| `name` | VARCHAR(128) | NOT NULL | - | 页面名称 |
| `owner_id` | BIGINT | FK → user.id, NOT NULL | - | 创建者 |
| `dsl` | LONGTEXT | NOT NULL | - | 页面描述语言（JSON格式布局） |
| `compiled_plugin_id` | BIGINT | FK → plugin.id | NULL | 编译后生成的插件ID |
| `status` | VARCHAR(16) | NOT NULL | 'DRAFT' | DRAFT / PUBLISHED |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |
| `updated_at` | DATETIME | ON UPDATE | CURRENT_TIMESTAMP | |
| `deleted_at` | DATETIME | | NULL | |

---

#### 10. 低代码组件库表 `lowcode_component`

| 字段名 | 类型 | 约束 | 默认值 | 说明 |
|---|---|---|---|---|
| `id` | BIGINT | PK AUTO_INCREMENT | - | |
| `component_key` | VARCHAR(64) | UNIQUE NOT NULL | - | 组件唯一标识，如 `Input` `Table` |
| `name` | VARCHAR(64) | NOT NULL | - | 显示名称 |
| `category` | VARCHAR(32) | NOT NULL | - | 分类：FORM / DISPLAY / LAYOUT |
| `icon` | VARCHAR(64) | | NULL | 图标 |
| `default_props` | JSON | | NULL | 默认属性 |
| `props_schema` | JSON | | NULL | 可配置属性的JSON Schema |
| `version` | VARCHAR(16) | NOT NULL | '1.0.0' | 版本号 |
| `status` | VARCHAR(16) | NOT NULL | 'ACTIVE' | ACTIVE / DEPRECATED |
| `created_at` | DATETIME | NOT NULL | CURRENT_TIMESTAMP | |

---

### 六、审计日志设计（Elasticsearch 存储）

由于审计日志量大且需要全文检索，**不存储在MySQL**，而是使用Elasticsearch。MySQL中仅保留`execution_task`表的概要信息。

#### ES索引 `wasafe_execution_logs` 主要字段

| 字段名 | 类型 | 说明 |
|---|---|---|
| `task_uuid` | keyword | 任务ID |
| `plugin_id` | long | 插件ID |
| `plugin_name` | text | 插件名称 |
| `trigger_user_id` | long | 触发用户ID |
| `trigger_username` | keyword | 用户名 |
| `status` | keyword | 执行状态 |
| `input_params` | text | 输入参数（全文检索） |
| `result` | text | 执行结果 |
| `error_message` | text | 错误信息 |
| `duration_ms` | integer | 耗时 |
| `memory_used_mb` | integer | 内存占用 |
| `executor_node` | keyword | 执行节点 |
| `@timestamp` | date | 执行完成时间 |
| `trace_id` | keyword | 链路追踪ID |

---

### 七、分库分表与扩展性考虑

| 阶段 | 策略 | 说明 |
|---|---|---|
| **MVP** | 单库单表 | 所有表位于同一数据库 `wasafe`，无需分片 |
| **一期优化** | 读写分离 | MySQL主从复制，读请求走从库 |
| **二期扩展** | 垂直分库 | 将 `market_*` 表移至独立数据库 `wasafe_market` |
| **三期扩展** | 水平分表 | `execution_task` 按月分表（如 `execution_task_202601`）或按 `plugin_id` 取模分表 |

**`execution_task` 分表建议**：随着执行记录快速增长，建议在二期时采用**按月分表**策略，应用层通过MyBatis-Plus动态表名或ShardingSphere实现。

---

### 八、初始化数据脚本（MVP必需）

```
-- 插入默认管理员
INSERT INTO `user` (`username`, `password_hash`, `role`, `status`) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'ADMIN', 1);
-- 密码为 "admin123" 的BCrypt哈希

-- 插入示例部门
INSERT INTO `department` (`id`, `name`, `parent_id`, `path`) 
VALUES (1, '技术部', 0, '/1'), (2, '产品部', 0, '/2');

-- 插入低代码基础组件（三期占位，可暂不执行）
