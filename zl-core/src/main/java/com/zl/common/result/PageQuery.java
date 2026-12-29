package com.zl.common.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 分页查询入参
 *
 * @Auther GuihaoLv
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 默认页码 */
    private static final long DEFAULT_PAGE_NUM = 1L;
    /** 默认每页大小 */
    private static final long DEFAULT_PAGE_SIZE = 10L;
    /** 最大每页大小 */
    private static final long MAX_PAGE_SIZE = 200L;

    /** 当前页码（从 1 开始） */
    private Long pageNum;

    /** 每页大小（1..200） */
    private Long pageSize;

    /** 排序字段（由调用方做白名单映射，防 SQL 注入） */
    private String sortBy;

    /** 排序方向：asc / desc */
    private String sortOrder;

    /**
     * 归一化分页参数：页码最小为 1，页大小限定在 1..200，超出自动截断；
     * 排序方向仅接受 asc / desc（忽略大小写），非法值置空。
     */
    public void normalize() {
        if (pageNum == null || pageNum < 1) {
            pageNum = DEFAULT_PAGE_NUM;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
        if (pageSize > MAX_PAGE_SIZE) {
            pageSize = MAX_PAGE_SIZE;
        }
        if (sortOrder != null) {
            String order = sortOrder.trim().toLowerCase();
            if ("asc".equals(order) || "desc".equals(order)) {
                sortOrder = order;
            } else {
                sortOrder = null;
            }
        }
    }
}