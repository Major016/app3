package cn.fintecher.fplms.common.web;

import com.querydsl.core.BooleanBuilder;

import java.text.ParseException;

/**
 * @author
 * 使用elasticsearch查询请求
 */
public abstract class BaseSearchRequest {
    /**
     * QueryBuilder
     * @return
     * @throws ParseException
     */
    protected abstract BooleanBuilder generateQueryBuilder() throws ParseException;

    protected String[] splitValue(String value) {
        String regex = ",|，|\\s+";
        return value.split(regex);
    }
}
