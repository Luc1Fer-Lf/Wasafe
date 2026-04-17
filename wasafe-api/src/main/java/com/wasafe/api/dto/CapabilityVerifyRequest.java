package com.wasafe.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 能力令牌验证请求DTO
 */
@Data
@Schema(description = "能力令牌验证请求")
public class CapabilityVerifyRequest {

    @Schema(description = "用户ID", example = "123456")
    private Long userId;

    @Schema(description = "插件UUID", example = "plugin_abc123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "插件UUID不能为空")
    private String pluginUuid;

    @Schema(description = "能力令牌", example = "READ_FILE|WRITE_FILE", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "能力令牌不能为空")
    private String capabilityToken;

    @Schema(description = "操作类型", example = "EXECUTE", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "操作类型不能为空")
    private String operationType;
}