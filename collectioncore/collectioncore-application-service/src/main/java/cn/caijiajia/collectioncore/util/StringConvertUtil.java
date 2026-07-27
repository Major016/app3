package cn.caijiajia.collectioncore.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @description: 字符串转换工具类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-03-23 21:17
 **/
public class StringConvertUtil {

    private static final Pattern p = Pattern.compile("\\d{7,}");

    /**
     * 转义处理下划线通配符
     * @param condStr
     * @return
     */
    public static String escapeLike_(String condStr) {
        if (condStr != null) {
            condStr = condStr.replaceAll("_", "\\\\_");
        }
        return condStr;
    }

    /**
     * 需自定义SQL联合ESCAPE使用
     * @param condStr
     * @return
     */
    public static String escapeLikeStr(String condStr) {
        if (condStr != null) {
            condStr = condStr.replaceAll("/", "//");
            condStr = condStr.replaceAll("_", "/_");
            condStr = condStr.replaceAll("%", "/%");
        }
        return condStr;
    }

    /**
     * 备注脱敏
     *
     * @param remark 备注
     * @return 字符串
     */
    public static String encryptRemark(String remark) {
        if (StringUtils.isEmpty(remark)) {
            return "";
        }
        Matcher m = p.matcher(remark);
        while (m.find()) {
            String x = "";
            String v = "";
            StringBuilder i = new StringBuilder();
            if (m.group() != null) {
                x = m.group().substring(m.group().length() - 2, m.group().length());
                v = m.group().substring(0, m.group().length() - 2);
                for (int j = 0; j < v.length(); j++) {
                    i.append("*");
                }
                remark = remark.replaceFirst(m.group(), i + x);
            }
        }
        return remark;
    }
}
