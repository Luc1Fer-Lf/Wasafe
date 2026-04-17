package com.wasafe.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("department")
public class Department extends BaseEntity {
    /**
     * 部门名称
     */
    private String name;

    /**
     * 上级部门ID，0表示顶级
     */
    private Long parentId;

    /**
     * 路径，如 /1/2/3，便于递归查询
     */
    private String path;

    /**
     * 排序
     */
    private Integer sortOrder;
}