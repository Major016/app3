package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.collectionmeasure.domain.enums.IndexSourceEnum;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.caijiajia.collectionmeasure.domain.constant.Constants.*;

/**
 * @description: 字符串转换工具类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-07-17 21:17
 **/
public class StringConvertUtil {

    /**
     *  获取随机UUID
     * @return string
     */
    public static String getUUID(){
        return UUID.randomUUID().toString().replace(LINE, "").toLowerCase();
    }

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
     * 转义处理下划线通配符并返回likeStr
     * @param condStr
     * @return
     */
    public static String escapeAllLike_(String condStr) {
        if (StringUtils.isNotBlank(condStr)) {
            condStr = "%"+escapeLike_(condStr)+"%";
        }
        return condStr;
    }

    /**
     * 需自定义SQL联合ESCAPE使用
     * @param condStr
     * @return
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
     * @param str
     * @param spot
     * @return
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
     * @param strList
     * @param spot
     * @return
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
     * @param expStr
     * @param subIndexCodes
     * @return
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
     * @param expStr
     * @param subIndexCodesMap
     * @return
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
     * @param expression
     * @return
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
    public static List<String> generateIndexCode(String indexSource) {
        IndexSourceEnum sourceEnum = IndexSourceEnum.getByCode(indexSource);
        if (null == sourceEnum){
            return null;
        }
        List<String> sourceAbbrList = new ArrayList<>(3);
        for (int i = 0; i < 3; i++) {
            sourceAbbrList.add(sourceEnum.getAbbr() + generateRandomString(RandomUtils.nextInt(3, 15)));
        }
        return sourceAbbrList;
    }

    public static String generateRandomString(int length) {
        StringBuilder randomString = new StringBuilder("_");
        Random random = new Random();
        for (int i =0;i< length; i++) {
            randomString.append(genCodeCharacters.charAt(random.nextInt(genCodeCharacters.length())));
        }
        return randomString.toString();
    }

}
