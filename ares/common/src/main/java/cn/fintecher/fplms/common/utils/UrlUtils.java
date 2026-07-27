package cn.fintecher.fplms.common.utils;


import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Created by ChenChang on 2017/8/25.
 */
public class UrlUtils {

    public static final String SUFFIX = "&";
    public static final String EQUAL_SIGN = "&";

    /**
     * 将url参数转换成map
     *
     * @param param aa=11&bb=22&cc=33
     * @return
     */
    public static Map<String, String> getUrlParams(String param) {
        Map<String, String> map = new HashMap<>(0);
        if (StringUtils.isBlank(param)) {
            return map;
        }
        String[] params = param.split(SUFFIX);
        for (String s : params) {
            String[] p = s.split(EQUAL_SIGN);
            if (p.length == 2) {
                map.put(p[0], p[1]);
            }
        }
        return map;
    }

    /**
     * 将map转换成url
     *
     * @param map
     * @return
     */
    public static String getUrlParamsByMap(Map<String, Object> map) {
        if (map == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue());
            sb.append(SUFFIX);
        }
        String s = sb.toString();
        if (s.endsWith(SUFFIX)) {
            s = StringUtils.substringBeforeLast(s, SUFFIX);
        }
        return s;
    }
}
