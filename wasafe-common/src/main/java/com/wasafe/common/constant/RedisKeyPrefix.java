package com.wasafe.common.constant;

/**
 * Redis Key 前缀常量
 * <p>
 * 规范：{service}:{module}:{id}
 * 示例：wasafe:auth:token:user_123
 * </p>
 */
public class RedisKeyPrefix {
    /**
     * 认证服务前缀
     */
    public static final String AUTH = "wasafe:auth";

    /**
     * 核心服务前缀
     */
    public static final String CORE = "wasafe:core";

    /**
     * 执行器服务前缀
     */
    public static final String EXECUTOR = "wasafe:executor";

    // ========== 认证模块 ==========
    /**
     * 用户Token存储
     * 格式：wasafe:auth:token:{userId}
     */
    public static final String USER_TOKEN = AUTH + ":token:%s";

    /**
     * 验证码存储
     * 格式：wasafe:auth:captcha:{key}
     */
    public static final String CAPTCHA = AUTH + ":captcha:%s";

    // ========== 核心模块 ==========
    /**
     * 插件缓存
     * 格式：wasafe:core:plugin:{pluginUuid}
     */
    public static final String PLUGIN_CACHE = CORE + ":plugin:%s";

    /**
     * 插件列表缓存
     * 格式：wasafe:core:plugin:list:{ownerId}:{pageNum}
     */
    public static final String PLUGIN_LIST_CACHE = CORE + ":plugin:list:%s:%d";

    /**
     * 任务结果缓存
     * 格式：wasafe:core:task:result:{taskUuid}
     */
    public static final String TASK_RESULT_CACHE = CORE + ":task:result:%s";

    /**
     * 任务状态锁（防止重复执行）
     * 格式：wasafe:core:task:lock:{taskUuid}
     */
    public static final String TASK_LOCK = CORE + ":task:lock:%s";

    // ========== 执行器模块 ==========
    /**
     * 执行器节点心跳
     * 格式：wasafe:executor:heartbeat:{nodeId}
     */
    public static final String EXECUTOR_HEARTBEAT = EXECUTOR + ":heartbeat:%s";

    /**
     * 执行器负载
     * 格式：wasafe:executor:load:{nodeId}
     */
    public static final String EXECUTOR_LOAD = EXECUTOR + ":load:%s";

    // ========== 通用 ==========
    /**
     * 分布式锁前缀
     * 格式：wasafe:lock:{resource}
     */
    public static final String DISTRIBUTED_LOCK = "wasafe:lock:%s";

    /**
     * 限流器前缀
     * 格式：wasafe:rate:limit:{resource}:{userId}
     */
    public static final String RATE_LIMITER = "wasafe:rate:limit:%s:%s";

    /**
     * 构建完整的Redis Key
     *
     * @param pattern Key模式
     * @param args 参数
     * @return 完整的Key
     */
    public static String buildKey(String pattern, Object... args) {
        return String.format(pattern, args);
    }
}