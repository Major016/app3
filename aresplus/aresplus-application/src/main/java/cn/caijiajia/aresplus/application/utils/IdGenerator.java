package cn.caijiajia.aresplus.application.utils;

import cn.hutool.core.util.IdUtil;

import java.util.UUID;

/**
 * 生成id
 *
 * @author liuyafei
 */
public class IdGenerator {

    public static String createBusinessNo() {
        return IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * randomUUID
     *
     * @return String
     */
    public static String randomUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * randomUUID
     *
     * @return String
     */
    public static String randomUUIDWithOutPlaten() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    /**
     * currentTimeMillis
     *
     * @param prefix prefix
     * @return String
     */
    public static String getSnowflakeNextIdStr(String prefix) {
        return prefix + IdUtil.getSnowflakeNextIdStr();
    }
}
