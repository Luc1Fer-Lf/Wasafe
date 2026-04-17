package com.wasafe.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作类型枚举（用于数据库权限控制）
 */
@Getter
@AllArgsConstructor
public enum OperationTypeEnum {
    /**
     * 查询
     */
    SELECT("SELECT", "查询"),

    /**
     * 插入
     */
    INSERT("INSERT", "插入"),

    /**
     * 更新
     */
    UPDATE("UPDATE", "更新"),

    /**
     * 删除
     */
    DELETE("DELETE", "删除");

    /**
     * 操作类型代码
     */
    private final String code;

    /**
     * 操作类型描述
     */
    private final String description;

    /**
     * 根据代码查找枚举
     *
     * @param code 操作类型代码
     * @return 对应的枚举
     */
    public static OperationTypeEnum fromCode(String code) {
        for (OperationTypeEnum type : OperationTypeEnum.values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的操作类型: " + code);
    }
}