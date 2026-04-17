package com.wasafe.common.constant;

/**
 * RabbitMQ 消息队列常量
 */
public class MQConstant {
    // ========== 交换机 ==========
    /**
     * 任务执行交换机（直连）
     */
    public static final String TASK_EXCHANGE = "wasafe.task.exchange";

    /**
     * 死信交换机
     */
    public static final String TASK_DLX_EXCHANGE = "wasafe.task.dlx.exchange";

    // ========== 队列 ==========
    /**
     * 任务执行队列
     */
    public static final String TASK_QUEUE = "wasafe.task.queue";

    /**
     * 任务死信队列
     */
    public static final String TASK_DLX_QUEUE = "wasafe.task.dlx.queue";

    /**
     * 任务重试队列
     */
    public static final String TASK_RETRY_QUEUE = "wasafe.task.retry.queue";

    // ========== 路由键 ==========
    /**
     * 任务执行路由键
     */
    public static final String TASK_ROUTING_KEY = "wasafe.task.routing";

    /**
     * 任务死信路由键
     */
    public static final String TASK_DLX_ROUTING_KEY = "wasafe.task.dlx.routing";

    /**
     * 任务重试路由键
     */
    public static final String TASK_RETRY_ROUTING_KEY = "wasafe.task.retry.routing";

    // ========== 消息属性 ==========
    /**
     * 任务最大重试次数
     */
    public static final int TASK_MAX_RETRIES = 3;

    /**
     * 任务重试延迟（毫秒）：5秒
     */
    public static final long TASK_RETRY_DELAY_MS = 5000L;

    /**
     * 任务TTL（毫秒）：默认30分钟
     */
    public static final long TASK_TTL_MS = 30 * 60 * 1000L;
}