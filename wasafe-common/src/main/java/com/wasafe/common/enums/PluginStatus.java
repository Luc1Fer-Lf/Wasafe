package com.wasafe.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 插件状态枚举
 */
@Getter
@AllArgsConstructor
public enum PluginStatus {
    /**
     * 草稿
     */
    DRAFT("DRAFT", "草稿"),

    /**
     * 已发布
     */
    PUBLISHED("PUBLISHED", "已发布"),

    /**
     * 已废弃
     */
    DEPRECATED("DEPRECATED", "已废弃");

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
    public static PluginStatus fromCode(String code) {
        for (PluginStatus status : PluginStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的插件状态: " + code);
    }

    /**
     * 判断插件是否可执行（已发布状态）
     *
     * @return 是否可执行
     */
    public boolean isExecutable() {
        return this == PUBLISHED;
    }
}