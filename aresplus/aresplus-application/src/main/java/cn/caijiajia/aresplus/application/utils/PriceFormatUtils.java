package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.aresplus.dto.common.Constants;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;


/**
 * 金额转换工具
 */
public class PriceFormatUtils {
    private static final String DECIMAL_FORMAT = "0.00";
    private static final BigDecimal PENNY_DIVIDE_UNIT = new BigDecimal("100");

    /**
     * 分 转换为 元
     *
     * @param value   金额
     * @param isPenny 是否为分
     * @return 金额(String)
     */
    public static String getStringFormatValue(Object value, boolean isPenny) {
        return getStringFormatValue(value, isPenny, DECIMAL_FORMAT);
    }

    /**
     * 分 转换为 元
     *
     * @param value   金额
     * @param isPenny 是否为分
     * @param pattern 格式
     * @return 金额(String)
     */
    public static String getStringFormatValue(Object value, boolean isPenny, String pattern) {
        if (value == null) {
            return null;
        }

        BigDecimal decimalValue = new BigDecimal(String.valueOf(value));
        if (isPenny) {
            decimalValue = decimalValue.divide(PENNY_DIVIDE_UNIT);
        }

        DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
        decimalFormat.applyPattern(pattern);

        return decimalFormat.format(decimalValue);
    }

    /**
     * 分 转换为 元
     *
     * @param value 金额
     * @return 金额(String)
     */
    public static BigDecimal getStringFormatValue(Object value) {
        if (value == null) {
            return null;
        }
        BigDecimal decimalValue = new BigDecimal(String.valueOf(value));
        return decimalValue.movePointLeft(Constants.TWO);
    }

    /**
     * 元 转换为 分
     *
     * @param value   金额
     * @param isPenny 是否为分
     * @return 金额(Integer)
     */
    public static Integer getIntegerFormatValue(Object value, boolean isPenny) {
        Integer formatValue = null;
        if (value != null) {
            String amount = StringUtils.trim(String.valueOf(value));
            BigDecimal decimalValue = new BigDecimal(amount);

            if (!isPenny) {
                decimalValue = decimalValue.multiply(PENNY_DIVIDE_UNIT);
            }
            formatValue = decimalValue.intValue();
        }

        return formatValue;
    }

    /**
     * 加法
     *
     * @param source 原数据
     * @param target 目标数据
     * @return 新数据
     */
    public static Integer add(Integer source, Integer target) {
        if (source == null && target == null) {
            return null;
        }

        if (source != null && target == null) {
            return source;
        }

        if (source == null) {
            return target;
        }

        source += target;
        return source;
    }

    /**
     * 元 转换为 分
     *
     * @param value 金额
     * @return 金额(Integer)
     */
    public static Integer getIntegerFormatValue(BigDecimal value) {
        Integer formatValue = null;
        if (value != null) {
            BigDecimal multiply = value.multiply(PENNY_DIVIDE_UNIT);
            formatValue = multiply.intValue();
        }
        return formatValue;
    }

    /**
     * 元 转换为 分
     *
     * @param value 金额
     * @return 金额(Integer)
     */
    public static BigDecimal multiplyHundred(BigDecimal value) {
        if (value != null) {
            return value.multiply(PENNY_DIVIDE_UNIT);
        }
        return null;
    }

    /**
     * 分 转换为 元
     *
     * @param input input
     * @return BigDecimal
     */
    public static BigDecimal transformRmb(Integer input) {
        if (input == null) {
            return null;
        }
        return new BigDecimal(input).divide(PENNY_DIVIDE_UNIT, 2, RoundingMode.HALF_UP);
    }

    /**
     * 分 转换为 元
     *
     * @param input input
     * @return BigDecimal
     */
    public static BigDecimal transformRmbByBigDecimal(BigDecimal input) {
        if (input == null) {
            return null;
        }
        return input.divide(PENNY_DIVIDE_UNIT, 2, RoundingMode.HALF_UP);
    }

    /**
     * 求和
     *
     * @param inputs 输入
     * @return BigDecimal 和
     */
    public static BigDecimal sum(BigDecimal... inputs) {
        BigDecimal total = new BigDecimal("0");
        for (BigDecimal input : inputs) {
            if (input != null) {
                total = total.add(input);
            }
        }
        return total;
    }

    /**
     * 保留2位小数
     *
     * @param value 金额
     * @return BigDecimal
     */
    public static BigDecimal defaultSetTwoDecimal(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}

