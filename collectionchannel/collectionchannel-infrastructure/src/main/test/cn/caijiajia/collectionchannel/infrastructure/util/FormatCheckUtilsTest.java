package cn.caijiajia.collectionchannel.infrastructure.util;

import junit.framework.TestCase;

public class FormatCheckUtilsTest extends TestCase {

    public void testCheckMobile() {
        assert !FormatCheckUtils.checkMobile("1234567890");
        assert !FormatCheckUtils.checkMobile("02345678901");
        assert FormatCheckUtils.checkMobile("12345678901");
        assert !FormatCheckUtils.checkMobile("123456789012");
    }

    public void testCheckBankCardNo() {
        assert !FormatCheckUtils.checkBankCardNo("123456789012345678");
        assert !FormatCheckUtils.checkBankCardNo("A23456789012345678");
        assert FormatCheckUtils.checkBankCardNo("1234567890123456789");
        assert !FormatCheckUtils.checkBankCardNo("A1234567890123456789");
        assert !FormatCheckUtils.checkBankCardNo("A234567890123456789");
        assert !FormatCheckUtils.checkBankCardNo("12345678901234567891");
        assert !FormatCheckUtils.checkBankCardNo("A12345678901234567891");
    }

    public void testCheckPercentage() {
        assert !FormatCheckUtils.checkPercentage("-1");
        assert !FormatCheckUtils.checkPercentage("-1%");
        assert !FormatCheckUtils.checkPercentage("-1.1");
        assert !FormatCheckUtils.checkPercentage("-1.112313123123123");
        assert !FormatCheckUtils.checkPercentage("0");
        assert FormatCheckUtils.checkPercentage("0%");
        assert !FormatCheckUtils.checkPercentage("1");
        assert FormatCheckUtils.checkPercentage("1%");
        assert !FormatCheckUtils.checkPercentage("1.1");
        assert FormatCheckUtils.checkPercentage("1.1%");
        assert !FormatCheckUtils.checkPercentage("2.123");
        assert !FormatCheckUtils.checkPercentage("2.123%");
        assert !FormatCheckUtils.checkPercentage("2.12000000003");
        assert !FormatCheckUtils.checkPercentage("2.12000000003%");
        assert !FormatCheckUtils.checkPercentage("2222");
        assert FormatCheckUtils.checkPercentage("2222%");
        assert !FormatCheckUtils.checkPercentage("99999999999999999999");
        assert FormatCheckUtils.checkPercentage("99999999999999999999%");
    }

    public void testCheckAmount() {
        assert !FormatCheckUtils.checkAmount("-1");
        assert !FormatCheckUtils.checkAmount("-1.1");
        assert !FormatCheckUtils.checkAmount("-1.112313123123123");
        assert FormatCheckUtils.checkAmount("0");
        assert FormatCheckUtils.checkAmount("1");
        assert FormatCheckUtils.checkAmount("1.1");
        assert !FormatCheckUtils.checkAmount("2.123");
        assert !FormatCheckUtils.checkAmount("2.12000000003");
        assert FormatCheckUtils.checkAmount("2222");
        assert FormatCheckUtils.checkAmount("99999999999999999999");
    }

    public void testCheckPositiveInteger() {
        assert !FormatCheckUtils.checkPositiveInteger("-99999999999999999999");
        assert !FormatCheckUtils.checkPositiveInteger("-1a");
        assert !FormatCheckUtils.checkPositiveInteger("-1");
        assert !FormatCheckUtils.checkPositiveInteger("-1.1");
        assert !FormatCheckUtils.checkPositiveInteger("0");
        assert FormatCheckUtils.checkPositiveInteger("1");
        assert !FormatCheckUtils.checkPositiveInteger("a1");
        assert !FormatCheckUtils.checkPositiveInteger("1.1");
        assert !FormatCheckUtils.checkPositiveInteger("2.222");
        assert FormatCheckUtils.checkPositiveInteger("99999999999999999999");
    }

    public void testCheckNonNegativeInteger() {
        assert !FormatCheckUtils.checkNonNegativeInteger("-99999999999999999999");
        assert !FormatCheckUtils.checkNonNegativeInteger("-1a");
        assert !FormatCheckUtils.checkNonNegativeInteger("-1");
        assert !FormatCheckUtils.checkNonNegativeInteger("-1.1");
        assert FormatCheckUtils.checkNonNegativeInteger("0");
        assert FormatCheckUtils.checkNonNegativeInteger("1");
        assert !FormatCheckUtils.checkNonNegativeInteger("a1");
        assert !FormatCheckUtils.checkNonNegativeInteger("1.1");
        assert !FormatCheckUtils.checkNonNegativeInteger("2.222");
        assert FormatCheckUtils.checkNonNegativeInteger("99999999999999999999");
    }

    public void testCheckInteger() {
        assert FormatCheckUtils.checkInteger("-99999999999999999999");
        assert !FormatCheckUtils.checkInteger("-1a");
        assert FormatCheckUtils.checkInteger("-1");
        assert !FormatCheckUtils.checkInteger("-1.1");
        assert FormatCheckUtils.checkInteger("0");
        assert FormatCheckUtils.checkInteger("1");
        assert !FormatCheckUtils.checkInteger("a1");
        assert !FormatCheckUtils.checkInteger("1.1");
        assert !FormatCheckUtils.checkInteger("2.222");
        assert FormatCheckUtils.checkInteger("99999999999999999999");
    }

}