package cn.caijiajia.themis.application.utils;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class BigDecimalUtilTest {

    @Test
    void isBetween() {
        BigDecimal value = new BigDecimal("3");
        BigDecimal min = new BigDecimal("2");
        BigDecimal max = new BigDecimal("4");
        assert BigDecimalUtil.isBetween(value, min, max);
    }

    @Test
    void isBetweenAndAllEqual() {
        BigDecimal value = new BigDecimal("2");
        BigDecimal min = new BigDecimal("2");
        BigDecimal max = new BigDecimal("4");
        assert BigDecimalUtil.isBetweenAndAllEqual(value, min, max);
    }

    @Test
    void isBetweenAndBackEqual() {
        BigDecimal value = new BigDecimal("4");
        BigDecimal min = new BigDecimal("2");
        BigDecimal max = new BigDecimal("4");
        assert BigDecimalUtil.isBetweenAndBackEqual(value, min, max);
    }

    @Test
    void arithmeticOfDifference() {
        BigDecimal denominatorMin = new BigDecimal("1");
        BigDecimal denominatorMax = new BigDecimal("3");
        BigDecimal numeratorMin = new BigDecimal("2");
        BigDecimal numeratorMax = new BigDecimal("4");
        BigDecimal result = BigDecimalUtil.arithmeticOfDifference(denominatorMin, denominatorMax, numeratorMin, numeratorMax);
        assert (new BigDecimal("1")).compareTo(result) == 0;
    }

    @Test
    void getString() {
        BigDecimal value = new BigDecimal("3.1415926");
        String result = BigDecimalUtil.getString(value);
        assert "3.141593".equals(result);
    }

    @Test
    void isOddNumber() {
        BigDecimal total = new BigDecimal("5");
        assert BigDecimalUtil.isOddNumber(total);
    }

    @Test
    void isEvenNumber() {
        BigDecimal total = new BigDecimal("4");
        assert BigDecimalUtil.isEvenNumber(total);
    }
}