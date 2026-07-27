package cn.caijiajia.aresplus.application.utils;

import org.apache.commons.lang.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * BigDecimalUtil
 *
 * @author shijianpeng
 */
public class BigDecimalUtil {
    public static final BigDecimal TWO = new BigDecimal("2");
    public static final BigDecimal HALF_ONE = new BigDecimal("0.5");
    public static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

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
     * isBetweenAndBackEqual
     *
     * @param value value
     * @param min   min
     * @param max   max
     * @return boolean
     */
    public static boolean isBetweenAndBackEqual(BigDecimal value, BigDecimal min, BigDecimal max) {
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
        if (value == null) {
            return StringUtils.EMPTY;
        }
        return value.setScale(2, RoundingMode.HALF_UP).toString();
    }

    /**
     * toYuan
     *
     * @param value value
     * @return BigDecimal
     */
    public static BigDecimal toYuan(Integer value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return (new BigDecimal(value)).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }

    /**
     * toYuan
     *
     * @param value value
     * @return BigDecimal
     */
    public static BigDecimal toYuan(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value.divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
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
}
