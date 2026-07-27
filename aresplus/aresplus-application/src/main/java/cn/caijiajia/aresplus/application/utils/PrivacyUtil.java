package cn.caijiajia.aresplus.application.utils;


import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 日志辅助类，用来处理敏感信息，进行脱敏
 * 加一行注释
 *
 * @author tyg
 */
@Component
public class PrivacyUtil {

    /**
     * 银行账户
     *
     * @param bankAcct bankAcct
     * @return String
     */
    public static String encryptBankAcct(String bankAcct) {
        if (bankAcct == null) {
            return "";
        }
        return replaceBetween(bankAcct, 0, bankAcct.length() - 4, null);
    }

    /**
     * 将字符串开始位置到结束位置之间的字符用指定字符替换
     *
     * @param sourceStr   待处理字符串
     * @param begin       开始位置
     * @param end         结束位置
     * @param replacement 替换字符
     * @return String
     */
    private static String replaceBetween(String sourceStr, int begin, int end, String replacement) {
        if (sourceStr == null) {
            return "";
        }
        if (replacement == null) {
            replacement = "*";
        }
        int replaceLength = end - begin;
        if (StringUtils.isNotBlank(sourceStr) && replaceLength > 0) {
            StringBuilder sb = new StringBuilder(sourceStr);
            sb.replace(begin, end, StringUtils.repeat(replacement, replaceLength));
            return sb.toString();
        } else {
            return sourceStr;
        }
    }

    /**
     * 只显示后2位，其他用*号替代 范例：*********03
     *
     * @param mobile
     * @return
     */
    public static String encryptMobile(String mobile){
        if (mobile == null) {
            return "";
        }
        return replaceBetween(mobile, 0, mobile.length() - 2, null);
    }

    /**
     * 客户email：显示前二后四，范例：abxx@xxx.com
     *
     * @param email email
     * @return String
     */
    public static String encryptEmail(String email) {
        return encryptDataAll(email);
    }
    /**
     * 数据全脱敏
     * @param data data
     * @return String
     */
    public static String encryptDataAll(String data){
        if(StringUtils.isEmpty(data)){
            return "";
        }
        StringBuilder i = new StringBuilder();
        for (int j = 0; j < 10; j++) {
            i.append("*");
        }
        return i.toString();
    }

}
