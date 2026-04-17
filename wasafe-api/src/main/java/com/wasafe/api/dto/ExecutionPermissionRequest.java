package com.wasafe.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 执行权限检查请求DTO
 */
@Data
@Schema(description = "执行权限检查请求")
public class ExecutionPermissionRequest {

    @Schema(description = "用户ID", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "插件UUID", example = "plugin_abc123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "插件UUID不能为空")
    private String pluginUuid;
}