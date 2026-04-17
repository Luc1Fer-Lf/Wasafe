package com.wasafe.common.dto;

import com.wasafe.common.constant.CommonConstant;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 分页查询参数基类
 */
@Data
@NoArgsConstructor
@Schema(description = "分页查询参数")
public class PageQuery {

    @Schema(description = "页码，从1开始", example = "1", defaultValue = "1")
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = CommonConstant.DEFAULT_PAGE_NUM;

    @Schema(description = "每页大小", example = "10", defaultValue = "10")
    @Min(value = 1, message = "每页大小不能小于1")
    @Max(value = CommonConstant.MAX_PAGE_SIZE, message = "每页大小不能超过" + CommonConstant.MAX_PAGE_SIZE)
    private Integer pageSize = CommonConstant.DEFAULT_PAGE_SIZE;

    /**
     * 创建分页查询参数
     *
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页查询参数
     */
    public static PageQuery of(Integer pageNum, Integer pageSize) {
        PageQuery query = new PageQuery();
        if (pageNum != null) {
            query.setPageNum(pageNum);
        }
        if (pageSize != null) {
            query.setPageSize(pageSize);
        }
        return query;
    }

    /**
     * 计算偏移量（用于SQL LIMIT）
     *
     * @return 偏移量
     */
    public Long getOffset() {
        return (long) (pageNum - 1) * pageSize;
    }
}