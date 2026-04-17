package com.wasafe.core.controller;

import com.wasafe.common.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器，用于验证网关路由和CORS配置
 *
 * @author Wasafe Team
 */
@Slf4j
@RestController
@RequestMapping("/api/test")
public class TestController {

    /**
     * 健康检查接口
     * @return 成功响应
     */
    @GetMapping("/ping")
    public Result<String> ping() {
        log.debug("TestController.ping() called");
        return Result.success("pong");
    }

    /**
     * 获取当前时间戳
     * @return 当前时间戳
     */
    @GetMapping("/timestamp")
    public Result<Long> timestamp() {
        log.debug("TestController.timestamp() called");
        return Result.success(System.currentTimeMillis());
    }
}