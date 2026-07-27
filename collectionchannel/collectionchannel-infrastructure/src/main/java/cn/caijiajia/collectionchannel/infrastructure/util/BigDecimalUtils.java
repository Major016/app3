package cn.caijiajia.collectionchannel.infrastructure.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * Utils
 *
 * @author shijianpeng
 */
public class BigDecimalUtils {
    private static final String DECIMAL_FORMAT = "0.00";
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    /**
     * 转化Rmb为元
     *
     * @param input input
     * @return BigDecimal
     */
    public static BigDecimal transformPoints2Yuan(BigDecimal input) {
        if (input == null) {
            return null;
        }
        return input.divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }


    /**
     * 转化Rmb为分
     *
     * @param input input
     * @return BigDecimal
     */
    public static Integer transformRmb(BigDecimal input) {
        if (input == null) {
            return null;
        }
        return input.multiply(ONE_HUNDRED).intValue();
    }

    /**
     * 转化Rmb
     *
     * @param input input
     * @return BigDecimal
     */
    public static BigDecimal transformRmb(Integer input) {
        if (input == null) {
            return null;
        }
        return new BigDecimal(input).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }

    /**
     * 转化Rmb
     *
     * @param input input
     * @return String
     */
    public static String transformRmbStr(Integer input) {
        BigDecimal result = BigDecimalUtils.transformRmb(input);
        if (result == null) {
            return null;
        }
        return transformRmbStr(result);
    }

    /**
     * 转化Rmb
     *
     * @param input input
     * @return String
     */
    public static String transformRmbStr(BigDecimal input) {
        if (input == null) {
            return null;
        }
        DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
        decimalFormat.applyPattern(DECIMAL_FORMAT);
        return decimalFormat.format(input);
    }
}
