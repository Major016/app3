package cn.fintecher.fplms.service.utils;

import org.junit.Test;

import java.math.BigDecimal;

public class PriceFormatUtilsTest {

    @Test
    public void testGetStringFormatValueWhenValueIsNullAndIsPennyIsTrue() {

        PriceFormatUtils.getStringFormatValue(null, true);
        PriceFormatUtils.getStringFormatValue(123, true);
        PriceFormatUtils.getStringFormatValue(123, false);
        PriceFormatUtils.getStringFormatValue(new BigDecimal("123"));
        PriceFormatUtils.getStringFormatValue(new BigDecimal("123"),"0.00");

        PriceFormatUtils.getIntegerFormatValue(null,true);
        PriceFormatUtils.getIntegerFormatValue(123,true);
        PriceFormatUtils.getIntegerFormatValue(123,false);
        PriceFormatUtils.add(null,null);
        PriceFormatUtils.add(123,null);
        PriceFormatUtils.add(null,123);
        PriceFormatUtils.add(321,123);

        assert (new BigDecimal("1")).compareTo(PriceFormatUtils.transformRmb(100)) == 0;
        assert null == PriceFormatUtils.transformRmb(null);

    }

    @Test
    public void testTransformRmbByBigDecimalNull() {
        assert null == PriceFormatUtils.transformRmbByBigDecimal(null);
    }

    @Test
    public void testTransformRmbByBigDecimal() {
        assert null != PriceFormatUtils.transformRmbByBigDecimal(new BigDecimal(11));
    }

}