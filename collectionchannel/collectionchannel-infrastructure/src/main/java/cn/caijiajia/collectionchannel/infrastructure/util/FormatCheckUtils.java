package cn.caijiajia.collectionchannel.infrastructure.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 格式校验
 *
 * @author shijianpeng
 */
public class FormatCheckUtils {
    /**
     * 手机校验
     */
    private static final Pattern MOBILE = Pattern.compile("^1\\d{10}$");
    /**
     * 连续的19位数字
     */
    private static final Pattern BANK_CARD_NO = Pattern.compile("^\\d{19}$");
    /**
     * 百分数，小数点后最多保留两位小数
     */
    private static final Pattern PERCENTAGE = Pattern.compile("^(([1-9]\\d*|0)(.\\d{1,2})?)%$");
    /**
     * 金额校验，允许小数点后最多两位小数
     */
    private static final Pattern AMOUNT = Pattern.compile("^(([1-9]\\d*)(.\\d{1,2})?)|(0(.\\d{1,2})?)$");
    /**
     * 正整数
     */
    private static final Pattern POSITIVE_INTEGER = Pattern.compile("^[1-9]\\d*$");
    /**
     * 非负整数
     */
    private static final Pattern NON_NEGATIVE_INTEGER = Pattern.compile("^\\d+$");
    /**
     * 整数
     */
    private static final Pattern INTEGER = Pattern.compile("^-?\\d+$");

    /**
     * Check mobile boolean.
     *
     * @param str the str
     * @return the boolean
     */
    public static boolean checkMobile(String str) {
        return checkByPattern(str, MOBILE);
    }

    /**
     * Check bank card no boolean.
     *
     * @param str the str
     * @return the boolean
     */
    public static boolean checkBankCardNo(String str) {
        return checkByPattern(str, BANK_CARD_NO);
    }

    /**
     * Check percentage boolean.
     *
     * @param str the str
     * @return the boolean
     */
    public static boolean checkPercentage(String str) {
        return checkByPattern(str, PERCENTAGE);
    }

    /**
     * Check amount boolean.
     *
     * @param str the str
     * @return the boolean
     */
    public static boolean checkAmount(String str) {
        return checkByPattern(str, AMOUNT);
    }

    /**
     * Check positive integer boolean.
     *
     * @param str the str
     * @return the boolean
     */
    public static boolean checkPositiveInteger(String str) {
        return checkByPattern(str, POSITIVE_INTEGER);
    }

    /**
     * Check non negative integer boolean.
     *
     * @param str the str
     * @return the boolean
     */
    public static boolean checkNonNegativeInteger(String str) {
        return checkByPattern(str, NON_NEGATIVE_INTEGER);
    }

    /**
     * Check integer boolean.
     *
     * @param str the str
     * @return the boolean
     */
    public static boolean checkInteger(String str) {
        return checkByPattern(str, INTEGER);
    }

    /**
     * Check by pattern boolean.
     *
     * @param str the str
     * @param p   the p
     * @return the boolean
     */
    public static boolean checkByPattern(String str, Pattern p) {
        Matcher m = p.matcher(str);
        return m.matches();
    }

}
