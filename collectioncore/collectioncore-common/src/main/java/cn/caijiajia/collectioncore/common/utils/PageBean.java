package cn.caijiajia.collectioncore.common.utils;

import lombok.Data;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/9 13:06
 */
@Data
public class PageBean<T> {

    /**
     * 总记录数
     */

    private long total;

    private int pageNum;

    private int pageSize;

    /**
     * 结果集
     */

    private List<T> list;

    public PageBean() {
    }

    public PageBean(List<T> list, long total) {
        this.list = list;
        this.total = total;
    }
}
