package com.campus.runner.common.result;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long pageNum;
    private Long pageSize;
    private Long totalPage;
    private Long total;
    private List<T> list;

    public PageResult() {
    }

    public PageResult(List<T> list) {
        this.list = list;
    }

    public PageResult(Page<T> page) {
        this.pageNum = page.getCurrent();
        this.pageSize = page.getSize();
        this.totalPage = page.getPages();
        this.total = page.getTotal();
        this.list = page.getRecords();
    }

    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(page);
    }

    public static <T> PageResult<T> of(List<T> list) {
        return new PageResult<>(list);
    }
}
