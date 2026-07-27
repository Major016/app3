package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.List;

@Data
public class PageBean<T> {
    private long recordTotalCount;
    private List<T> data;
}