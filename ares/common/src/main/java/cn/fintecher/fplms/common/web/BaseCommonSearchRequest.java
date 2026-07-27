package cn.fintecher.fplms.common.web;


import com.querydsl.core.BooleanBuilder;


/**
 * @author
 * 使用Mysql查询请求
 */
public abstract class BaseCommonSearchRequest {

    /**
     * BooleanBuilder
     * @return
     */
    public abstract BooleanBuilder generateQueryBuilder();

    protected String[] splitValue(String value) {
        String regex = ",|，|\\s+";
        return value.split(regex);
    }
}
