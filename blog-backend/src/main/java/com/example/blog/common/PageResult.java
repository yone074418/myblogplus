package com.example.blog.common;

import java.util.List;

public class PageResult<T> {

    private final List<T> list;
    private final long total;
    private final long pageNum;
    private final long pageSize;

    public PageResult(List<T> list, long total, long pageNum, long pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    public List<T> getList() {
        return list;
    }

    public long getTotal() {
        return total;
    }

    public long getPageNum() {
        return pageNum;
    }

    public long getPageSize() {
        return pageSize;
    }
}
