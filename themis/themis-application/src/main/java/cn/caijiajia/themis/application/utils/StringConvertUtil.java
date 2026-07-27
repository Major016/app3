package cn.caijiajia.themis.application.utils;

import cn.caijiajia.themis.domain.constant.Constants;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.caijiajia.themis.domain.constant.Constants.SINGLE_QUOTA;

/**
 * The type String convert util.
 *
 * @description: 字符串转换工具类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022 -07-17 21:17
 */
public class StringConvertUtil {

    /**
     * 获取随机UUID
     *
     * @return string uuid
     */
    public static String getUUID() {
        return UUID.randomUUID().toString().replace(Constants.LINE, "").toLowerCase();
    }

    /**
     * trim
     *
     * @param condStr condStr
     * @return String
     */
    public static String trimAndEscapeAllLike_(String condStr) {
        if (StringUtils.isBlank(condStr)) {
            return condStr;
        }
        // trim
        condStr = condStr.trim();
        // escapeAllLike_
        return escapeAllLike_(condStr);
    }

    /**
     * 转义处理下划线通配符
     *
     * @param condStr the cond str
     * @return string
     */
    public static String escapeLike_(String condStr) {
        if (condStr != null) {
            condStr = condStr.replaceAll("_", "\\\\_");
        }
        return condStr;
    }

    /**
     * 转义处理下划线通配符并返回likeStr
     *
     * @param condStr the cond str
     * @return string
     */
    public static String escapeAllLike_(String condStr) {
        if (StringUtils.isNotBlank(condStr)) {
            condStr = "%"+escapeLike_(condStr)+"%";
        }
        return condStr;
    }

    /**
     * 需自定义SQL联合ESCAPE使用
     *
     * @param condStr the cond str
     * @return string
     */
    public static String escapeLikeSelfStr(String condStr) {
        if (condStr != null) {
            condStr = condStr.replaceAll("/", "//");
            condStr = condStr.replaceAll("_", "/_");
            condStr = condStr.replaceAll("%", "/%");
        }
        return condStr;
    }

    /**
     * 字符串转换为字符List
     *
     * @param str  the str
     * @param spot the spot
     * @return list
     */
    public static List<String> str2List(String str, String spot) {
        if (str == null || str.trim().length() == 0) {
            return null;
        }
        if (!str.contains(spot)) {
            return Arrays.asList(str);
        }
        return Arrays.asList(str.split(spot));
    }

    /**
     * List转换为字符
     *
     * @param strList the str list
     * @param spot    the spot
     * @return string
     */
    public static String list2Str(Collection<String> strList, String spot) {
        if (strList == null || strList.size() == 0) {
            return null;
        }
        StringBuilder strBud = new StringBuilder();
        for (String code : strList) {
            strBud.append(code).append(spot);
        }
        return strBud.substring(0,strBud.lastIndexOf(spot));
    }

    /**
     * 公式表达式是否包含所有code
     *
     * @param expStr        the exp str
     * @param subIndexCodes the sub index codes
     * @return boolean
     */
    public static boolean expStrContainsAllCode(String expStr, List<String> subIndexCodes) {
        for (String code : subIndexCodes) {
            if (code.equals("")){
                continue;
            }
            // 'code'全包含
            if (expStr.indexOf(SINGLE_QUOTA + code + SINGLE_QUOTA) < 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * 公式表达式转换为表达式(code和name相互替换)
     *
     * @param expStr           the exp str
     * @param subIndexCodesMap the sub index codes map
     * @return string
     */
    public static String expCodeNameConvert(String expStr, Map<String,String> subIndexCodesMap) {
        // 替换''的code为name
        for (Map.Entry<String,String> entry : subIndexCodesMap.entrySet()) {
            expStr = expStr.replaceAll(SINGLE_QUOTA + entry.getKey() + SINGLE_QUOTA, SINGLE_QUOTA + entry.getValue() + SINGLE_QUOTA);
        }
        return expStr;
    }

    /**
     * 绩效表达式解析出指标集合
     *
     * @param expression the expression
     * @return list
     */
    public static List<String> expressionSplit(String expression){
        if (expression == null || expression.trim().length() == 0) {
            return null;
        }
        String pattern = "\\'[^']*\\'";
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(expression);
        List<String> expCodeList = new ArrayList<>();
        while (m.find()){
            expCodeList.add(m.group().replaceAll(SINGLE_QUOTA,""));
        }
        return expCodeList;
    }

    /**
     * Pad string with spaces string.
     *
     * @param str       the str
     * @param maxLength the max length
     * @return the string
     */
    public static String padStringWithSpaces(String str, int maxLength) {
        int strLength = str.length();

        if (strLength <= maxLength) {
            StringBuilder sb = new StringBuilder(str);
            while (sb.length() < maxLength) {
                sb.append(" ");
            }
            String paddedString = sb.toString();
            return paddedString;
        } else {
            return str;
        }
    }

    /**
     * 剪短msg
     *
     * @param msg          msg
     * @param msgMaxLength msg最长大小
     * @return String
     */
    public static String cutShort(String msg, Integer msgMaxLength) {
        if (StringUtils.isBlank(msg)) {
            return msg;
        }
        return msg.length() > msgMaxLength ? msg.substring(0, msgMaxLength) : msg;
    }

    /**
     * 格式化文件名称
     *
     * @param fileName 文件名称
     */
    public static String formatFileName(String fileName) {
        // 替换英文逗号
        return fileName.replaceAll(Constants.COMMA_EN, "")
                // 替换除最后一个的英文点号
                .replaceAll("\\.(?=.*\\.)", "");
    }

}
