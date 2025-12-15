package com.shenkong.vo;

import lombok.Data;
import java.util.List;

/**
 * 通用分页结果VO（所有分页场景复用）
 */
@Data
public class PageResult<T> {
    // 当前页码
    private Integer pageIndex;
    // 页大小
    private Integer pageSize;
    // 总条数
    private Long total;
    // 总页数
    private Integer totalPages;
    // 分页数据列表
    private List<T> list;

    // 快速构建分页结果
    public static <T> PageResult<T> build(Integer pageIndex, Integer pageSize, Long total, List<T> list) {
        PageResult<T> result = new PageResult<>();
        result.setPageIndex(pageIndex);
        result.setPageSize(pageSize);
        result.setTotal(total);

        result.setTotalPages(total % pageSize == 0 ? (int) (total / pageSize) : (int) (total / pageSize) + 1);
        result.setList(list);
        return result;
    }
}