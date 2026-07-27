package cn.caijiajia.aresplus.dto.common;

public abstract class BaseCommonSearchRequest {

    protected String[] splitValue(String value) {
        String regex = ",|，|\\s+";
        return value.split(regex);
    }
}