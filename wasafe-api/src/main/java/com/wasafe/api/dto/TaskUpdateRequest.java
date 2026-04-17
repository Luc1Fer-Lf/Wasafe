package com.wasafe.api.dto;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 任务更新请求DTO
 */
@Data
@Schema(description = "任务更新请求")
public class TaskUpdateRequest {

    @Schema(description = "任务UUID", example = "task_abc123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "任务UUID不能为空")
    private String taskUuid;

    @Schema(description = "任务状态", example = "SUCCESS", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "任务状态不能为空")
    private String status;

    @Schema(description = "执行结果（成功时）")
    private JsonNode result;

    @Schema(description = "结果大小（字节）", example = "1024")
    private Integer resultSize;

    @Schema(description = "错误码（失败时）", example = "WASM_EXECUTION_ERROR")
    private String errorCode;

    @Schema(description = "错误信息（失败时）", example = "Wasm执行出错")
    private String errorMessage;

    @Schema(description = "错误堆栈（失败时）")
    private String errorStack;

    @Schema(description = "实际内存峰值（MB）", example = "64")
    private Integer memoryUsedMb;

    @Schema(description = "Wasm指令消耗量", example = "1000000")
    private Long fuelConsumed;

    @Schema(description = "执行耗时（毫秒）", example = "1500")
    private Integer durationMs;

    @Schema(description = "执行节点标识", example = "executor-node-1")
    private String executorNode;
}