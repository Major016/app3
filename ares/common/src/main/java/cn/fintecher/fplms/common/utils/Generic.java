package cn.fintecher.fplms.common.utils;


import java.util.List;

/**
 *  @author
 * 此泛型类用来传参数用
 * Created by qijigui on 2018-02-01.
 */

public class Generic<T> {

    private T t;
    private List<T> tList;

    public T getT() {
        return t;
    }

    public void setT(T t) {
        this.t = t;
    }

    public List<T> gettList() {
        return tList;
    }

    public void settList(List<T> tList) {
        this.tList = tList;
    }
}
