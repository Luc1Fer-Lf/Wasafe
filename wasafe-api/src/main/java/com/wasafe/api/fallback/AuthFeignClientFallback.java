package com.wasafe.api.fallback;

import com.wasafe.api.dto.CapabilityVerifyRequest;
import com.wasafe.api.dto.CapabilityVerifyResponse;
import com.wasafe.api.dto.ExecutionPermissionRequest;
import com.wasafe.api.feign.AuthFeignClient;
import com.wasafe.common.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 认证授权服务Feign客户端降级处理
 */
@Slf4j
@Component
public class AuthFeignClientFallback implements AuthFeignClient {

    @Override
    public Result<CapabilityVerifyResponse> verifyCapability(CapabilityVerifyRequest request) {
        log.warn("Auth服务降级: verifyCapability, userId={}, pluginUuid={}",
                request.getUserId(), request.getPluginUuid());
        // 返回验证失败，服务不可用
        return Result.error(503, "认证服务暂时不可用，请稍后重试");
    }

    @Override
    public Result<Boolean> checkExecutionPermission(ExecutionPermissionRequest request) {
        log.warn("Auth服务降级: checkExecutionPermission, userId={}, pluginUuid={}",
                request.getUserId(), request.getPluginUuid());
        // 返回false，拒绝执行（安全起见）
        return Result.success(false);
    }
}