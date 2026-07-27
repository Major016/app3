package cn.caijiajia.collectionmeasure.application.utils;

import junit.framework.TestCase;

import java.math.BigDecimal;

public class BigDecimalUtilTest extends TestCase {

    public void testIsBetween() {
        assert !BigDecimalUtil.isBetween(new BigDecimal("-0.1"), BigDecimal.ZERO, BigDecimal.ONE);
        assert !BigDecimalUtil.isBetween(new BigDecimal("0"), BigDecimal.ZERO, BigDecimal.ONE);
        assert BigDecimalUtil.isBetween(new BigDecimal("0.5"), BigDecimal.ZERO, BigDecimal.ONE);
        assert !BigDecimalUtil.isBetween(new BigDecimal("1"), BigDecimal.ZERO, BigDecimal.ONE);
        assert !BigDecimalUtil.isBetween(new BigDecimal("1.1"), BigDecimal.ZERO, BigDecimal.ONE);
    }

    public void testIsBetweenAndAllEqual() {
        assert !BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("-0.1"), BigDecimal.ZERO, BigDecimal.ONE);
        assert BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("0"), BigDecimal.ZERO, BigDecimal.ONE);
        assert BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("0.5"), BigDecimal.ZERO, BigDecimal.ONE);
        assert BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("1"), BigDecimal.ZERO, BigDecimal.ONE);
        assert !BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("1.1"), BigDecimal.ZERO, BigDecimal.ONE);
    }

    public void testIsBetweenAndFrontEqual() {
        assert !BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("-0.1"), BigDecimal.ZERO, BigDecimal.ONE);
        assert BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("0"), BigDecimal.ZERO, BigDecimal.ONE);
        assert BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("0.5"), BigDecimal.ZERO, BigDecimal.ONE);
        assert BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("1"), BigDecimal.ZERO, BigDecimal.ONE);
        assert !BigDecimalUtil.isBetweenAndAllEqual(new BigDecimal("1.1"), BigDecimal.ZERO, BigDecimal.ONE);
    }

    public void testArithmeticOfDifference() {
        assert BigDecimal.ONE.compareTo(BigDecimalUtil.arithmeticOfDifference(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ONE)) == 0;
        assert BigDecimal.ONE.multiply(new BigDecimal("-1")).compareTo(BigDecimalUtil.arithmeticOfDifference(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.TEN)) == 0;
        assert new BigDecimal("-0.1").compareTo(BigDecimalUtil.arithmeticOfDifference(new BigDecimal("10"), new BigDecimal("0"), new BigDecimal("1"), new BigDecimal("2"))) == 0;
    }
}