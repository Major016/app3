package cn.fintecher.fplms.service.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;


/**
 * 金额转换工具
 */
@Slf4j
public class PriceFormatUtils {
    private static final String DECIMAL_FORMAT = "0.00";
    private static final BigDecimal PENNY_DIVIDE_UNIT = new BigDecimal("100");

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
     * @param value 金额
     * @param isPenny 是否为分
     * @return 金额(String)
     */
    public static String getStringFormatValue(Object value, boolean isPenny){
        return getStringFormatValue(value, isPenny, DECIMAL_FORMAT);
    }
    
    /**
     * 分 转换为 元
     * @param value 金额
     * @param isPenny 是否为分
     * @param pattern 格式
     * @return 金额(String)
     */
    public static String getStringFormatValue(Object value, boolean isPenny, String pattern){
        if(value == null) {
        	return null;
		}

        BigDecimal decimalValue = new BigDecimal(String.valueOf(value));
        if(isPenny){
            decimalValue = decimalValue.divide(PENNY_DIVIDE_UNIT);
        }

		DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
        decimalFormat.applyPattern(pattern);

        return decimalFormat.format(decimalValue);
    }

    /**
     * BigDecimal转为String，单位不变
     *
     * @param value value
     * @return String
     */
    public static String getStringFormatValue(BigDecimal value) {
        return getStringFormatValue(value, DECIMAL_FORMAT);
    }

    /**
     * BigDecimal转为String，单位不变
     *
     * @param value   value
     * @param pattern pattern
     * @return String
     */
    public static String getStringFormatValue(BigDecimal value, String pattern) {
        DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
        decimalFormat.applyPattern(pattern);
        return decimalFormat.format(value);
    }

    /**
     * 元 转换为 分
     * @param value 金额
     * @param isPenny 是否为分
     * @return 金额(Integer)
     */
    public static Integer getIntegerFormatValue(Object value, boolean isPenny) {
        Integer formatValue = null;
        if (value != null) {
            String amount = StringUtils.trim(String.valueOf(value));
            BigDecimal decimalValue;
            try {
                decimalValue = new BigDecimal(amount);
            } catch(Exception e) {
                log.warn("金额转化失败 (拟转化值：{}): {}", amount,e.getMessage(), e);
                throw new NumberFormatException(String.format("金额转化失败 (拟转化值：%s)", amount));
            }

            if(!isPenny){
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
}

