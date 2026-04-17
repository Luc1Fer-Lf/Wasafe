package com.wasafe.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 执行任务实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("execution_task")
public class ExecutionTask extends BaseEntity {
    /**
     * 对外任务ID（UUID）
     */
    @TableField("task_uuid")
    private String taskUuid;

    /**
     * 执行的插件ID
     */
    private Long pluginId;

    /**
     * 执行时的插件版本快照
     */
    private Integer pluginVersion;

    /**
     * 触发用户ID
     */
    private Long triggerUserId;

    /**
     * 输入参数（脱敏后）
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private JsonNode inputParams;

    /**
     * 参数哈希，用于去重/缓存
     */
    private String inputParamsHash;

    /**
     * 状态：PENDING/RUNNING/SUCCESS/FAILED/TIMEOUT/CANCELLED
     */
    private String status;

    /**
     * 执行节点标识
     */
    private String executorNode;

    /**
     * 优先级1-10，数字越大优先级越高
     */
    private Integer priority;

    /**
     * 开始执行时间
     */
    private LocalDateTime startedAt;

    /**
     * 结束时间
     */
    private LocalDateTime finishedAt;

    /**
     * 执行耗时（毫秒）
     */
    private Integer durationMs;

    /**
     * 执行成功时的返回结果
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private JsonNode result;

    /**
     * 结果大小（字节）
     */
    private Integer resultSize;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误详情
     */
    private String errorMessage;

    /**
     * 错误堆栈
     */
    private String errorStack;

    /**
     * 实际内存峰值（MB）
     */
    private Integer memoryUsedMb;

    /**
     * Wasm指令消耗量
     */
    private Long fuelConsumed;

    /**
     * 重试次数
     */
    private Integer retryCount;
}