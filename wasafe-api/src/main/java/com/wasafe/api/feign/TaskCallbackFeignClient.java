package com.wasafe.api.feign;

import com.wasafe.api.dto.TaskUpdateRequest;
import com.wasafe.api.fallback.TaskCallbackFeignClientFallback;
import com.wasafe.common.dto.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

/**
 * 任务回调服务Feign客户端
 *
 * <p>服务名称：wasafe-core，对应Nacos注册的服务名</p>
 * <p>用于executor服务回调core服务更新任务状态</p>
 */
@FeignClient(
    name = "wasafe-core",
    contextId = "taskCallbackFeignClient",
    path = "/api/internal/task",
    fallback = TaskCallbackFeignClientFallback.class
)
public interface TaskCallbackFeignClient {

    /**
     * 更新任务执行状态
     *
     * @param request 任务更新请求
     * @return 更新结果
     */
    @PostMapping("/update")
    Result<Void> updateTask(@Valid @RequestBody TaskUpdateRequest request);

    /**
     * 心跳检测（用于executor健康检查）
     *
     * @return 是否正常
     */
    @PostMapping("/heartbeat")
    Result<Boolean> heartbeat();
}