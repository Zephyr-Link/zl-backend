package com.zl.common.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

 /**
 * 分页查询结果类
 * @param <T> 记录类型
 * @Auther GuihaoLv
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private Long total;

    /** 当前页码（从 1 开始） */
    private Long pageNum;

    /** 每页大小 */
    private Long pageSize;

    /** 当前页的数据集合 */
    private List<T> records;
}