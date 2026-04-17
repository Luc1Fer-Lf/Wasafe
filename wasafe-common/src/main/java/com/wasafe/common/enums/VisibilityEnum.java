package com.wasafe.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 可见性枚举
 */
@Getter
@AllArgsConstructor
public enum VisibilityEnum {
    /**
     * 私有（仅创建者可见）
     */
    PRIVATE("PRIVATE", "私有"),

    /**
     * 团队（部门内可见）
     */
    TEAM("TEAM", "团队"),

    /**
     * 公开（所有人可见）
     */
    PUBLIC("PUBLIC", "公开");

    /**
     * 可见性代码（数据库存储值）
     */
    private final String code;

    /**
     * 可见性描述
     */
    private final String description;

    /**
     * 根据代码查找枚举
     *
     * @param code 可见性代码
     * @return 对应的枚举
     */
    public static VisibilityEnum fromCode(String code) {
        for (VisibilityEnum visibility : VisibilityEnum.values()) {
            if (visibility.getCode().equals(code)) {
                return visibility;
            }
        }
        throw new IllegalArgumentException("未知的可见性: " + code);
    }
}