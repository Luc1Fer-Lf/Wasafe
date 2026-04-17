package com.wasafe.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 插件实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("plugin")
public class Plugin extends BaseEntity {
    /**
     * 对外唯一标识（UUID）
     */
    @TableField("plugin_uuid")
    private String pluginUuid;

    /**
     * 插件名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建者ID
     */
    private Long ownerId;

    /**
     * 可见性：PRIVATE/TEAM/PUBLIC
     */
    private String visibility;

    /**
     * MinIO存储路径
     */
    private String wasmFilePath;

    /**
     * SHA256哈希
     */
    private String wasmFileHash;

    /**
     * 文件大小（字节）
     */
    private Long wasmFileSize;

    /**
     * Wasm导出函数名
     */
    private String entryFunction;

    /**
     * 输入参数JSON Schema，用于校验
     * 使用JsonNode存储JSON数据
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private JsonNode inputSchema;

    /**
     * 执行器类型：WASM/K8S_JOB/HTTP
     */
    private String executorType;

    /**
     * 执行超时（秒）
     */
    private Integer timeoutSeconds;

    /**
     * 内存上限（MB）
     */
    private Integer maxMemoryMb;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 状态：DRAFT/PUBLISHED/DEPRECATED
     */
    private String status;

    /**
     * 标签数组
     * 使用JsonNode存储JSON数组
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private JsonNode tags;

    /**
     * 软删除时间
     */
    @TableLogic
    private LocalDateTime deletedAt;
}