package cn.caijiajia.collectionmeasure.application.utils;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * BigDecimalUtil
 *
 * @author shijianpeng
 */
public class BigDecimalUtil {
    public static final BigDecimal TWO = new BigDecimal("2");
    public static final BigDecimal HALF_ONE = new BigDecimal("0.5");

    public static final BigDecimal ZERO = new BigDecimal("0.00");

    public static final String MILLENNIALS = "#,###";

    public static final String MILLENNIALS_TWO_DECIMAL = "#,###.00#";

    /**
     * isBetween
     *
     * @param value value
     * @param min   min
     * @param max   max
     * @return boolean
     */
    public static boolean isBetween(BigDecimal value, BigDecimal min, BigDecimal max) {
        return min.compareTo(value) < 0 && value.compareTo(max) < 0;
    }

    /**
     * isBetweenAndAllEqual
     *
     * @param value value
     * @param min   min
     * @param max   max
     * @return boolean
     */
    public static boolean isBetweenAndAllEqual(BigDecimal value, BigDecimal min, BigDecimal max) {
        return min.compareTo(value) <= 0 && value.compareTo(max) <= 0;
    }


    /**
     * isBetweenAndFrontEqual
     *
     * @param value value
     * @param min   min
     * @param max   max
     * @return boolean
     */
    public static boolean isBetweenAndFrontEqual(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (min.compareTo(max) == 0) {
            return value.compareTo(max) == 0;
        }
        return min.compareTo(value) < 0 && value.compareTo(max) <= 0;
    }

    /**
     * arithmeticOfDifference
     *
     * @param denominatorMin denominatorMin
     * @param denominatorMax denominatorMax
     * @param numeratorMin   numeratorMin
     * @param numeratorMax   numeratorMax
     * @return BigDecimal
     */
    public static BigDecimal arithmeticOfDifference(BigDecimal denominatorMin, BigDecimal denominatorMax, BigDecimal numeratorMin, BigDecimal numeratorMax) {
        BigDecimal denominator = denominatorMax.subtract(denominatorMin);
        if (BigDecimal.ZERO.compareTo(denominator) == 0) {
            return BigDecimal.ZERO;
        }
        return numeratorMax.subtract(numeratorMin).divide(denominator, 6, RoundingMode.HALF_UP);
    }

    /**
     * getString
     *
     * @param value value
     * @return String
     */
    public static String getString(BigDecimal value) {
        return value.setScale(6, RoundingMode.HALF_UP).toString();
    }

    /**
     * 是否是奇数
     *
     * @param total total
     * @return boolean true 是 false 否
     */
    public static boolean isOddNumber(BigDecimal total) {
        return total.remainder(TWO).compareTo(BigDecimal.ZERO) != 0;
    }

    /**
     * 是否是偶数
     *
     * @param total total
     * @return boolean true 是 false 否
     */
    public static boolean isEvenNumber(BigDecimal total) {
        return total.remainder(TWO).compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * 格式化数字，输出保留2位小数
     *
     * @param input input
     * @return String
     */
    public static String format(BigDecimal input) {
        if (input == null) {
            return StringUtils.EMPTY;
        }
        DecimalFormat decimalFormat = new DecimalFormat("0.00#");
        return decimalFormat.format(input);
    }

    /**
     * 格式化金额
     * @param amount       金额
     * @param scale        几位小数
     * @param roundingMode roundingMode
     * @return BigDecimal
     */
    public static BigDecimal formatAmount(BigDecimal amount, int scale, RoundingMode roundingMode){
        if (amount == null) {
            return ZERO;
        }
        roundingMode = roundingMode == null ? RoundingMode.HALF_UP : roundingMode;
        return amount.setScale(scale, roundingMode);
    }

    /**
     * string获取BigDecimal
     * @param string 字符串
     * @return BigDecimal
     */
    public static BigDecimal getBigDecimal(String string) {
        try {
            if (StringUtils.isEmpty(string)) {
                return ZERO;
            }
            return new BigDecimal(string);
        } catch (Exception e) {
            return ZERO;
        }
    }

    /**
     * 格式化金额 千分位
     * @param amount 金额
     * @param format 格式
     * @return String
     */
    public static String formatMillennials(BigDecimal amount, String format){
        DecimalFormat decimalFormat = new DecimalFormat(format);
        return decimalFormat.format(amount);
    }
}
