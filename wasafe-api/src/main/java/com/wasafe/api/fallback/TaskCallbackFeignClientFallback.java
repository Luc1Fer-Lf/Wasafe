package com.wasafe.api.fallback;

import com.wasafe.api.dto.TaskUpdateRequest;
import com.wasafe.api.feign.TaskCallbackFeignClient;
import com.wasafe.common.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 任务回调服务Feign客户端降级处理
 */
@Slf4j
@Component
public class TaskCallbackFeignClientFallback implements TaskCallbackFeignClient {

    @Override
    public Result<Void> updateTask(TaskUpdateRequest request) {
        log.error("Core服务降级: updateTask失败, taskUuid={}, status={}, 任务状态无法更新到核心服务",
                request.getTaskUuid(), request.getStatus());
        // 任务状态更新失败，返回错误
        // 注意：这里应该记录到本地日志或数据库，以便后续人工处理
        return Result.error(503, "核心服务暂时不可用，任务状态更新失败");
    }

    @Override
    public Result<Boolean> heartbeat() {
        log.warn("Core服务降级: heartbeat失败");
        return Result.success(false);
    }
}