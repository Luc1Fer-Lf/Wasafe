-- ============================================================
-- Wasafe 数据库建表脚本 v1.0
-- 适用版本: MySQL 8.0+
-- 字符集: utf8mb4
-- ============================================================

-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS `wasafe`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `wasafe`;

-- ============================================================
-- 一、核心表（MVP必须）
-- ============================================================

-- 1. 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                        `username` VARCHAR(64) NOT NULL COMMENT '登录名',
                        `password_hash` VARCHAR(128) NOT NULL COMMENT '密码哈希（BCrypt）',
                        `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
                        `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
                        `avatar_url` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
                        `dept_id` BIGINT DEFAULT NULL COMMENT '所属部门ID',
                        `role` VARCHAR(32) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN/USER',
                        `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
                        `last_login_at` DATETIME DEFAULT NULL COMMENT '最后登录时间',
                        `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        `deleted_at` DATETIME DEFAULT NULL COMMENT '软删除时间',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`),
                        KEY `idx_email` (`email`),
                        KEY `idx_dept_id` (`dept_id`),
                        KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 2. 部门表（简化组织架构）
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department` (
                              `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
                              `name` VARCHAR(64) NOT NULL COMMENT '部门名称',
                              `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '上级部门ID，0表示顶级',
                              `path` VARCHAR(256) DEFAULT NULL COMMENT '路径，如 /1/2/3，便于递归查询',
                              `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
                              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              PRIMARY KEY (`id`),
                              KEY `idx_parent_id` (`parent_id`),
                              KEY `idx_path` (`path`(64))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- 3. 插件表
DROP TABLE IF EXISTS `plugin`;
CREATE TABLE `plugin` (
                          `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '内部主键',
                          `plugin_uuid` VARCHAR(64) NOT NULL COMMENT '对外唯一标识（UUID）',
                          `name` VARCHAR(128) NOT NULL COMMENT '插件名称',
                          `description` TEXT DEFAULT NULL COMMENT '描述',
                          `owner_id` BIGINT NOT NULL COMMENT '创建者ID',
                          `visibility` VARCHAR(16) NOT NULL DEFAULT 'PRIVATE' COMMENT '可见性：PRIVATE/TEAM/PUBLIC',
                          `wasm_file_path` VARCHAR(512) NOT NULL COMMENT 'MinIO存储路径',
                          `wasm_file_hash` VARCHAR(128) DEFAULT NULL COMMENT 'SHA256哈希',
                          `wasm_file_size` BIGINT DEFAULT NULL COMMENT '文件大小（字节）',
                          `entry_function` VARCHAR(64) NOT NULL DEFAULT 'execute' COMMENT 'Wasm导出函数名',
                          `input_schema` JSON DEFAULT NULL COMMENT '输入参数JSON Schema，用于校验',
                          `executor_type` VARCHAR(32) NOT NULL DEFAULT 'WASM' COMMENT '执行器类型：WASM/K8S_JOB/HTTP',
                          `timeout_seconds` INT NOT NULL DEFAULT 30 COMMENT '执行超时（秒）',
                          `max_memory_mb` INT NOT NULL DEFAULT 128 COMMENT '内存上限（MB）',
                          `version` INT NOT NULL DEFAULT 1 COMMENT '版本号',
                          `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT/PUBLISHED/DEPRECATED',
                          `tags` JSON DEFAULT NULL COMMENT '标签数组',
                          `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          `deleted_at` DATETIME DEFAULT NULL COMMENT '软删除时间',
                          PRIMARY KEY (`id`),
                          UNIQUE KEY `uk_plugin_uuid` (`plugin_uuid`),
                          KEY `idx_owner_id` (`owner_id`),
                          KEY `idx_status` (`status`),
                          KEY `idx_visibility` (`visibility`),
                          KEY `idx_created_at` (`created_at`),
                          CONSTRAINT `fk_plugin_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='插件表';

-- 4. 能力令牌表
DROP TABLE IF EXISTS `capability`;
CREATE TABLE `capability` (
                              `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
                              `plugin_id` BIGINT NOT NULL COMMENT '插件ID（一对一）',
                              `allowed_tables` JSON DEFAULT NULL COMMENT '数据库表权限',
                              `allowed_http_endpoints` JSON DEFAULT NULL COMMENT 'HTTP接口白名单',
                              `allowed_commands` JSON DEFAULT NULL COMMENT '允许执行的系统命令（预留）',
                              `max_rows_per_query` INT NOT NULL DEFAULT 1000 COMMENT '单次查询最大返回行',
                              `rate_limit_per_minute` INT NOT NULL DEFAULT 60 COMMENT '每分钟最大调用次数',
                              `rate_limit_per_day` INT DEFAULT NULL COMMENT '每日调用上限',
                              `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `uk_plugin_id` (`plugin_id`),
                              CONSTRAINT `fk_capability_plugin` FOREIGN KEY (`plugin_id`) REFERENCES `plugin` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='能力令牌表';

-- 5. 执行任务表
DROP TABLE IF EXISTS `execution_task`;
CREATE TABLE `execution_task` (
                                  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
                                  `task_uuid` VARCHAR(64) NOT NULL COMMENT '对外任务ID（UUID）',
                                  `plugin_id` BIGINT NOT NULL COMMENT '执行的插件ID',
                                  `plugin_version` INT NOT NULL DEFAULT 1 COMMENT '执行时的插件版本快照',
                                  `trigger_user_id` BIGINT NOT NULL COMMENT '触发用户ID',
                                  `input_params` JSON DEFAULT NULL COMMENT '输入参数（脱敏后）',
                                  `input_params_hash` VARCHAR(64) DEFAULT NULL COMMENT '参数哈希，用于去重/缓存',
                                  `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/RUNNING/SUCCESS/FAILED/TIMEOUT/CANCELLED',
                                  `executor_node` VARCHAR(128) DEFAULT NULL COMMENT '执行节点标识',
                                  `priority` TINYINT NOT NULL DEFAULT 5 COMMENT '优先级1-10，数字越大优先级越高',
                                  `started_at` DATETIME DEFAULT NULL COMMENT '开始执行时间',
                                  `finished_at` DATETIME DEFAULT NULL COMMENT '结束时间',
                                  `duration_ms` INT DEFAULT NULL COMMENT '执行耗时（毫秒）',
                                  `result` JSON DEFAULT NULL COMMENT '执行成功时的返回结果',
                                  `result_size` INT DEFAULT NULL COMMENT '结果大小（字节）',
                                  `error_code` VARCHAR(32) DEFAULT NULL COMMENT '错误码',
                                  `error_message` TEXT DEFAULT NULL COMMENT '错误详情',
                                  `error_stack` TEXT DEFAULT NULL COMMENT '错误堆栈',
                                  `memory_used_mb` INT DEFAULT NULL COMMENT '实际内存峰值（MB）',
                                  `fuel_consumed` BIGINT DEFAULT NULL COMMENT 'Wasm指令消耗量',
                                  `retry_count` TINYINT NOT NULL DEFAULT 0 COMMENT '重试次数',
                                  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  UNIQUE KEY `uk_task_uuid` (`task_uuid`),
                                  KEY `idx_plugin_id` (`plugin_id`),
                                  KEY `idx_trigger_user_id` (`trigger_user_id`),
                                  KEY `idx_status` (`status`),
                                  KEY `idx_created_at` (`created_at`),
                                  KEY `idx_plugin_status_created` (`plugin_id`, `status`, `created_at`),
                                  CONSTRAINT `fk_task_plugin` FOREIGN KEY (`plugin_id`) REFERENCES `plugin` (`id`) ON DELETE CASCADE,
                                  CONSTRAINT `fk_task_trigger_user` FOREIGN KEY (`trigger_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='执行任务表';

-- 为 user 表补充外键（dept_id 关联 department）
ALTER TABLE `user` ADD CONSTRAINT `fk_user_dept` FOREIGN KEY (`dept_id`) REFERENCES `department` (`id`) ON DELETE SET NULL;

-- ============================================================
-- 二、初始化数据（MVP必需）
-- ============================================================

-- 插入默认部门
INSERT INTO `department` (`id`, `name`, `parent_id`, `path`, `sort_order`) VALUES
                                                                               (1, '技术部', 0, '/1', 1),
                                                                               (2, '产品部', 0, '/2', 2),
                                                                               (3, '数据部', 0, '/3', 3);

-- 插入默认管理员（密码为 "admin123" 的BCrypt哈希）
INSERT INTO `user` (`username`, `password_hash`, `email`, `dept_id`, `role`, `status`) VALUES
    ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@wasafe.local', 1, 'ADMIN', 1);

-- 可选：插入一个测试用户
INSERT INTO `user` (`username`, `password_hash`, `email`, `dept_id`, `role`, `status`) VALUES
    ('testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'test@wasafe.local', 3, 'USER', 1);

-- ============================================================
-- 三、二期扩展表（插件市场，MVP可先不执行）
-- 以下建表语句可根据需要取消注释
-- ============================================================

-- 6. 市场插件表
DROP TABLE IF EXISTS `market_plugin`;
CREATE TABLE `market_plugin` (
                                 `id` BIGINT NOT NULL AUTO_INCREMENT,
                                 `plugin_id` BIGINT NOT NULL COMMENT '原插件ID',
                                 `publisher_id` BIGINT NOT NULL COMMENT '发布者ID',
                                 `category` VARCHAR(32) NOT NULL COMMENT '分类：DATA/AI/OPS/REPORT/OTHER',
                                 `icon_url` VARCHAR(512) DEFAULT NULL,
                                 `readme` TEXT DEFAULT NULL,
                                 `changelog` TEXT DEFAULT NULL,
                                 `download_count` INT NOT NULL DEFAULT 0,
                                 `rating_avg` DECIMAL(2,1) NOT NULL DEFAULT 0.0,
                                 `rating_count` INT NOT NULL DEFAULT 0,
                                 `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/OFF_SHELF',
                                 `approved_by` BIGINT DEFAULT NULL,
                                 `approved_at` DATETIME DEFAULT NULL,
                                 `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                 PRIMARY KEY (`id`),
                                 UNIQUE KEY `uk_plugin_id` (`plugin_id`),
                                 KEY `idx_publisher_id` (`publisher_id`),
                                 KEY `idx_category` (`category`),
                                 KEY `idx_status` (`status`),
                                 KEY `idx_rating_avg` (`rating_avg` DESC),
                                 CONSTRAINT `fk_market_plugin` FOREIGN KEY (`plugin_id`) REFERENCES `plugin` (`id`) ON DELETE CASCADE,
                                 CONSTRAINT `fk_market_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `user` (`id`),
                                 CONSTRAINT `fk_market_approver` FOREIGN KEY (`approved_by`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='市场插件表';

-- 7. 插件评分表
DROP TABLE IF EXISTS `plugin_rating`;
CREATE TABLE `plugin_rating` (
                                 `id` BIGINT NOT NULL AUTO_INCREMENT,
                                 `market_plugin_id` BIGINT NOT NULL,
                                 `user_id` BIGINT NOT NULL,
                                 `rating` TINYINT NOT NULL COMMENT '评分1-5',
                                 `comment` TEXT DEFAULT NULL,
                                 `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                 PRIMARY KEY (`id`),
                                 UNIQUE KEY `uk_market_user` (`market_plugin_id`, `user_id`),
                                 CONSTRAINT `fk_rating_market` FOREIGN KEY (`market_plugin_id`) REFERENCES `market_plugin` (`id`) ON DELETE CASCADE,
                                 CONSTRAINT `fk_rating_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='插件评分表';

-- 8. 插件实例表
DROP TABLE IF EXISTS `plugin_instance`;
CREATE TABLE `plugin_instance` (
                                   `id` BIGINT NOT NULL AUTO_INCREMENT,
                                   `source_market_plugin_id` BIGINT NOT NULL,
                                   `instance_plugin_id` BIGINT NOT NULL,
                                   `user_id` BIGINT NOT NULL,
                                   `custom_config` JSON DEFAULT NULL,
                                   `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   PRIMARY KEY (`id`),
                                   UNIQUE KEY `uk_instance_plugin` (`instance_plugin_id`),
                                   KEY `idx_source_market` (`source_market_plugin_id`),
                                   KEY `idx_user_id` (`user_id`),
                                   CONSTRAINT `fk_instance_source` FOREIGN KEY (`source_market_plugin_id`) REFERENCES `market_plugin` (`id`) ON DELETE CASCADE,
                                   CONSTRAINT `fk_instance_plugin` FOREIGN KEY (`instance_plugin_id`) REFERENCES `plugin` (`id`) ON DELETE CASCADE,
                                   CONSTRAINT `fk_instance_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='插件实例表';
*/

-- ============================================================
-- 四、三期扩展表（低代码，MVP暂不执行）
-- ============================================================

-- 9. 低代码页面表
DROP TABLE IF EXISTS `lowcode_page`;
CREATE TABLE `lowcode_page` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT,
                                `page_uuid` VARCHAR(64) NOT NULL,
                                `name` VARCHAR(128) NOT NULL,
                                `owner_id` BIGINT NOT NULL,
                                `dsl` LONGTEXT NOT NULL,
                                `compiled_plugin_id` BIGINT DEFAULT NULL,
                                `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
                                `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                `deleted_at` DATETIME DEFAULT NULL,
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `uk_page_uuid` (`page_uuid`),
                                KEY `idx_owner_id` (`owner_id`),
                                CONSTRAINT `fk_page_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`id`),
                                CONSTRAINT `fk_page_plugin` FOREIGN KEY (`compiled_plugin_id`) REFERENCES `plugin` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='低代码页面表';

-- 10. 低代码组件库表
DROP TABLE IF EXISTS `lowcode_component`;
CREATE TABLE `lowcode_component` (
                                     `id` BIGINT NOT NULL AUTO_INCREMENT,
                                     `component_key` VARCHAR(64) NOT NULL,
                                     `name` VARCHAR(64) NOT NULL,
                                     `category` VARCHAR(32) NOT NULL,
                                     `icon` VARCHAR(64) DEFAULT NULL,
                                     `default_props` JSON DEFAULT NULL,
                                     `props_schema` JSON DEFAULT NULL,
                                     `version` VARCHAR(16) NOT NULL DEFAULT '1.0.0',
                                     `status` VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
                                     `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     PRIMARY KEY (`id`),
                                     UNIQUE KEY `uk_component_key` (`component_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='低代码组件库表';
*/