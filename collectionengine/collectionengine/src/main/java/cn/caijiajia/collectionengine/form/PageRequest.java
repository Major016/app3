package cn.caijiajia.collectionengine.form;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PageRequest {
    private static final Long MAX_ROWS = 50L;

    private static final Long DEFAULT_ROWS = 20L;

    private static final Long DEFAULT_PAGE_NUM = 1L;

    @NotNull(message = "页码不能为null")
    private Long pageNum;

    @NotNull(message = "每页大小不能为null")
    private Long pageSize;

    public long getPageNum() {
        if (pageNum == null|| pageNum == 0){
            return DEFAULT_PAGE_NUM;
        }
        return pageNum;
    }

    public long getPageSize() {
        if (pageSize == null || pageSize == 0){
            return DEFAULT_ROWS;
        }
        if (pageSize > MAX_ROWS){
            return MAX_ROWS;
        }
        return pageSize;
    }

    public void setPageNum(long pageNum) {
        this.pageNum = pageNum;
    }

    public void setPageSize(long pageSize) {
        this.pageSize = pageSize;
    }
}
