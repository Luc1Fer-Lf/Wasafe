package com.wasafe.api.feign;

import com.wasafe.api.dto.CapabilityVerifyRequest;
import com.wasafe.api.dto.CapabilityVerifyResponse;
import com.wasafe.api.dto.ExecutionPermissionRequest;
import com.wasafe.common.dto.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

/**
 * 认证授权服务Feign客户端
 *
 * <p>服务名称：wasafe-auth，对应Nacos注册的服务名</p>
 */
@FeignClient(
    name = "wasafe-auth",
    contextId = "authFeignClient",
    path = "/api/auth"
    // TODO: 需人工确认 - Fallback循环依赖编译问题，暂时注释，待后续解决
    // fallbackFactory = AuthFeignClientFallbackFactory.class
)
public interface AuthFeignClient {

    /**
     * 验证能力令牌
     *
     * @param request 验证请求
     * @return 验证结果
     */
    @PostMapping("/capability/verify")
    Result<CapabilityVerifyResponse> verifyCapability(@Valid @RequestBody CapabilityVerifyRequest request);

    /**
     * 检查用户是否拥有插件执行权限
     *
     * @param userId 用户ID
     * @param pluginUuid 插件UUID
     * @return 是否拥有权限
     */
    @PostMapping("/permission/check")
    Result<Boolean> checkExecutionPermission(@RequestBody ExecutionPermissionRequest request);
}