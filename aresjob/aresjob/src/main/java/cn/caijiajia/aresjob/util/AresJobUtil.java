package cn.caijiajia.aresjob.util;

import java.util.List;
import java.util.stream.Collectors;

public class AresJobUtil {

    /**
     * 将List<String>集合 转化为String
     * 如{"aaa","bbb"} To 'aaa','bbb'
     *
     * @param strlist
     * @return
     */
    public static String convertListToString(List<String> strlist) {
        return strlist.stream().map(s -> "'" + s + "'").collect(Collectors.joining(","));
    }
}
