package com.wasafe.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 能力令牌验证响应DTO
 */
@Data
@Schema(description = "能力令牌验证响应")
public class CapabilityVerifyResponse {

    @Schema(description = "是否验证通过", example = "true")
    private Boolean verified;

    @Schema(description = "验证失败时的错误码", example = "CAPABILITY_DENIED")
    private String errorCode;

    @Schema(description = "验证失败时的错误信息", example = "权限不足")
    private String errorMessage;

    @Schema(description = "用户所属部门ID", example = "1001")
    private Long departmentId;

    @Schema(description = "用户角色", example = "ADMIN")
    private String userRole;

    /**
     * 创建验证通过的响应
     *
     * @param departmentId 部门ID
     * @param userRole 用户角色
     * @return 验证响应
     */
    public static CapabilityVerifyResponse success(Long departmentId, String userRole) {
        CapabilityVerifyResponse response = new CapabilityVerifyResponse();
        response.setVerified(true);
        response.setDepartmentId(departmentId);
        response.setUserRole(userRole);
        return response;
    }

    /**
     * 创建验证失败的响应
     *
     * @param errorCode 错误码
     * @param errorMessage 错误信息
     * @return 验证响应
     */
    public static CapabilityVerifyResponse failed(String errorCode, String errorMessage) {
        CapabilityVerifyResponse response = new CapabilityVerifyResponse();
        response.setVerified(false);
        response.setErrorCode(errorCode);
        response.setErrorMessage(errorMessage);
        return response;
    }
}