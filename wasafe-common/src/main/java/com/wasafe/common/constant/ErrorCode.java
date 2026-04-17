package com.wasafe.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一错误码枚举
 * <p>
 * 错误码规范：
 * - 2xx: 成功
 * - 4xx: 客户端错误
 * - 5xx: 服务器错误
 * - 业务错误码: 1000-1999 通用错误, 2000-2999 认证授权, 3000-3999 插件相关, 4000-4999 执行相关
 * </p>
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ========== 通用错误码 (1000-1999) ==========
    SUCCESS(200, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂时不可用"),

    // 通用业务错误
    PARAM_VALIDATION_FAILED(1001, "参数校验失败"),
    DATA_NOT_FOUND(1002, "数据不存在"),
    DATA_ALREADY_EXISTS(1003, "数据已存在"),
    OPERATION_FAILED(1004, "操作失败"),

    // ========== 认证授权错误码 (2000-2999) ==========
    TOKEN_INVALID(2001, "令牌无效"),
    TOKEN_EXPIRED(2002, "令牌已过期"),
    LOGIN_FAILED(2003, "用户名或密码错误"),
    CAPABILITY_DENIED(2004, "能力令牌不足"),
    RATE_LIMIT_EXCEEDED(2005, "请求频率超限"),

    // ========== 插件相关错误码 (3000-3999) ==========
    PLUGIN_NOT_FOUND(3001, "插件不存在"),
    PLUGIN_NOT_PUBLISHED(3002, "插件未发布"),
    PLUGIN_FILE_INVALID(3003, "插件文件无效"),
    PLUGIN_FILE_TOO_LARGE(3004, "插件文件过大"),
    PLUGIN_EXECUTION_DENIED(3005, "插件执行权限不足"),

    // ========== 执行相关错误码 (4000-4999) ==========
    TASK_NOT_FOUND(4001, "任务不存在"),
    TASK_ALREADY_RUNNING(4002, "任务已在执行中"),
    TASK_TIMEOUT(4003, "任务执行超时"),
    TASK_CANCELLED(4004, "任务已取消"),
    EXECUTION_FAILED(4005, "执行失败"),
    WASM_EXECUTION_ERROR(4006, "Wasm执行错误"),
    MEMORY_LIMIT_EXCEEDED(4007, "内存使用超限"),

    // ========== 文件存储错误码 (5000-5999) ==========
    FILE_UPLOAD_FAILED(5001, "文件上传失败"),
    FILE_DOWNLOAD_FAILED(5002, "文件下载失败"),
    FILE_NOT_FOUND(5003, "文件不存在"),

    // ========== 队列相关错误码 (6000-6999) ==========
    QUEUE_FULL(6001, "队列已满"),
    MESSAGE_SEND_FAILED(6002, "消息发送失败");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误信息
     */
    private final String message;

    /**
     * 根据错误码查找枚举
     *
     * @param code 错误码
     * @return 对应的错误码枚举
     */
    public static ErrorCode fromCode(Integer code) {
        for (ErrorCode errorCode : ErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return INTERNAL_SERVER_ERROR;
    }
}