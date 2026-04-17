package com.wasafe.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 */
@Getter
@AllArgsConstructor
public enum TaskStatus {
    /**
     * 等待中（已创建，等待执行）
     */
    PENDING("PENDING", "等待中"),

    /**
     * 执行中
     */
    RUNNING("RUNNING", "执行中"),

    /**
     * 执行成功
     */
    SUCCESS("SUCCESS", "执行成功"),

    /**
     * 执行失败
     */
    FAILED("FAILED", "执行失败"),

    /**
     * 执行超时
     */
    TIMEOUT("TIMEOUT", "执行超时"),

    /**
     * 已取消
     */
    CANCELLED("CANCELLED", "已取消");

    /**
     * 状态码（数据库存储值）
     */
    private final String code;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 根据状态码查找枚举
     *
     * @param code 状态码
     * @return 对应的枚举
     */
    public static TaskStatus fromCode(String code) {
        for (TaskStatus status : TaskStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的任务状态: " + code);
    }

    /**
     * 判断是否为终态（不再变化的状态）
     *
     * @return 是否为终态
     */
    public boolean isFinal() {
        return this == SUCCESS || this == FAILED || this == TIMEOUT || this == CANCELLED;
    }

    /**
     * 判断是否为执行中的状态
     *
     * @return 是否为执行中
     */
    public boolean isProcessing() {
        return this == PENDING || this == RUNNING;
    }
}