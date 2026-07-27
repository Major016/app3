package cn.caijiajia.collectioncore.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * PriceFormatUtils
 *
 * @author yaosongbing
 **/
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PriceFormatUtils {

    private static final BigDecimal PENNY_DIVIDE_UNIT = new BigDecimal("100");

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

}
