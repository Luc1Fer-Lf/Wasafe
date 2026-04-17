package com.wasafe.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 执行器类型枚举
 */
@Getter
@AllArgsConstructor
public enum ExecutorTypeEnum {
    /**
     * WebAssembly 执行器（使用 Chicory）
     */
    WASM("WASM", "WebAssembly"),

    /**
     * Kubernetes Job 执行器（预留）
     */
    K8S_JOB("K8S_JOB", "Kubernetes Job"),

    /**
     * HTTP 调用执行器（预留）
     */
    HTTP("HTTP", "HTTP接口");

    /**
     * 执行器类型代码（数据库存储值）
     */
    private final String code;

    /**
     * 执行器类型描述
     */
    private final String description;

    /**
     * 根据代码查找枚举
     *
     * @param code 执行器类型代码
     * @return 对应的枚举
     */
    public static ExecutorTypeEnum fromCode(String code) {
        for (ExecutorTypeEnum type : ExecutorTypeEnum.values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的执行器类型: " + code);
    }
}