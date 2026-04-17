package com.wasafe.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 能力令牌实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("capability")
public class Capability extends BaseEntity {
    /**
     * 插件ID（一对一）
     */
    private Long pluginId;

    /**
     * 数据库表权限
     * JSON格式: {"table1": ["SELECT", "INSERT"], "table2": ["SELECT"]}
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private JsonNode allowedTables;

    /**
     * HTTP接口白名单
     * JSON格式: ["GET /api/users/*", "POST /api/data"]
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private JsonNode allowedHttpEndpoints;

    /**
     * 允许执行的系统命令（预留）
     * JSON格式: ["ls", "cat"]
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private JsonNode allowedCommands;

    /**
     * 单次查询最大返回行
     */
    private Integer maxRowsPerQuery;

    /**
     * 每分钟最大调用次数
     */
    private Integer rateLimitPerMinute;

    /**
     * 每日调用上限
     */
    private Integer rateLimitPerDay;
}