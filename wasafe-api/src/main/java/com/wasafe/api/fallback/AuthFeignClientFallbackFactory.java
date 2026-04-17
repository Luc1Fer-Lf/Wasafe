package com.wasafe.api.fallback;

import com.wasafe.api.dto.CapabilityVerifyRequest;
import com.wasafe.api.dto.CapabilityVerifyResponse;
import com.wasafe.api.dto.ExecutionPermissionRequest;
import com.wasafe.api.feign.AuthFeignClient;
import com.wasafe.common.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 认证授权服务Feign客户端降级工厂
 */
@Slf4j
@Component
public class AuthFeignClientFallbackFactory implements FallbackFactory<AuthFeignClient> {

    @Override
    public AuthFeignClient create(Throwable cause) {
        return new AuthFeignClientFallbackImpl(cause);
    }

    /**
     * 降级实现内部类
     */
    @Slf4j
    private static class AuthFeignClientFallbackImpl implements AuthFeignClient {
        private final Throwable cause;

        AuthFeignClientFallbackImpl(Throwable cause) {
            this.cause = cause;
            log.warn("AuthFeignClient降级触发，原因：{}", cause.getMessage());
        }

        @Override
        public Result<CapabilityVerifyResponse> verifyCapability(CapabilityVerifyRequest request) {
            log.warn("Auth服务降级: verifyCapability, userId={}, pluginUuid={}, 原因：{}",
                    request.getUserId(), request.getPluginUuid(), cause.getMessage());
            // 返回验证失败，服务不可用
            return Result.error(503, "认证服务暂时不可用，请稍后重试");
        }

        @Override
        public Result<Boolean> checkExecutionPermission(ExecutionPermissionRequest request) {
            log.warn("Auth服务降级: checkExecutionPermission, userId={}, pluginUuid={}, 原因：{}",
                    request.getUserId(), request.getPluginUuid(), cause.getMessage());
            // 返回false，拒绝执行（安全起见）
            return Result.success(false);
        }
    }
}