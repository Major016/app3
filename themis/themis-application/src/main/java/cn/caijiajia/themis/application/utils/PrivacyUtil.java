package cn.caijiajia.themis.application.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * The type Privacy util.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/20
 */
@Slf4j
public class PrivacyUtil {
    private PrivacyUtil() {
    }

    /**
     * 银行账户：显示后4，范例：***********4568
     *
     * @param bankAcct the bank acct
     * @return String string
     */
    public static String encryptBankAcct(String bankAcct) {
        if (bankAcct == null) {
            return "";
        }
        return replaceBetween(bankAcct, 0, bankAcct.length() - 4, null);
    }

    /**
     * 身份证：显示后2，范例：***********45
     *
     * @param idCard the id card
     * @return String string
     */
    public static String encryptIdCard(String idCard) {
        if (idCard == null) {
            return "";
        }
        return replaceBetween(idCard, 0, idCard.length() - 2, null);
    }

    /**
     * 只显示后4位，其他用*号替代 范例：*********7803
     *
     * @param mobile the mobile
     * @return string
     */
    public static String encryptMobile(String mobile){
        if (mobile == null) {
            return "";
        }
        return replaceBetween(mobile, 0, mobile.length() - 4, null);
    }

    /**
     * 只显示前6后2位，其他用*号替代 范例：*********03
     *
     * @param address the address
     * @return string
     */
    public static String encryptAddress(String address){
        if (address == null) {
            return "";
        }
        return replaceBetween(address, 6, address.length() - 2, null);
    }

    /**
     * 将字符串开始位置到结束位置之间的字符用指定字符替换
     *
     * @param sourceStr   待处理字符串
     * @param begin       开始位置
     * @param end         结束位置
     * @param replacement 替换字符
     * @return  String
     */
    public static String replaceBetween(String sourceStr, int begin, int end, String replacement) {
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
}
