package com.wasafe.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页响应包装类
 *
 * @param <T> 数据项类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    /**
     * 当前页码（从1开始）
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 数据列表
     */
    private List<T> data;

    /**
     * 创建分页响应
     *
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @param total 总记录数
     * @param data 数据列表
     * @param <T> 数据类型
     * @return 分页响应
     */
    public static <T> PageResult<T> of(Integer pageNum, Integer pageSize, Long total, List<T> data) {
        PageResult<T> result = new PageResult<>();
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        result.setTotal(total);
        result.setData(data);

        // 计算总页数
        if (total > 0 && pageSize > 0) {
            result.setTotalPages((int) Math.ceil((double) total / pageSize));
        } else {
            result.setTotalPages(0);
        }

        return result;
    }

    /**
     * 创建分页响应（使用Result包装）
     *
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @param total 总记录数
     * @param data 数据列表
     * @param <T> 数据类型
     * @return 包装后的分页响应
     */
    public static <T> Result<PageResult<T>> success(Integer pageNum, Integer pageSize, Long total, List<T> data) {
        return Result.success(of(pageNum, pageSize, total, data));
    }
}