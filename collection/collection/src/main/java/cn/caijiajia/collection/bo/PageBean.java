package cn.caijiajia.collection.bo;

import lombok.Data;

import java.util.List;

@Data
public class PageBean<T> {
    private long recordTotalCount;
    private List<T> data;
}
