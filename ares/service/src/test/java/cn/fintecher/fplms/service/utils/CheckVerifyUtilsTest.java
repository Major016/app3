package cn.fintecher.fplms.service.utils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(JUnit4.class)
public class CheckVerifyUtilsTest {

    @Test
    public void testIsValidEmail() {
        assertTrue(CheckVerifyUtils.checkEmail("test@example.com"));
        assertFalse(CheckVerifyUtils.checkEmail("test@example"));
        assertFalse(CheckVerifyUtils.checkEmail("testexample.com"));
    }

    @Test
    public void testIsValidPhoneNumber() {
        assertTrue(CheckVerifyUtils.isPhoneLegal("18217101802"));
        assertFalse(CheckVerifyUtils.isPhoneLegal("1234"));
        assertFalse(CheckVerifyUtils.isPhoneLegal("abcdefghij"));
    }


    @Test
    public void testIsChinaPhoneLegal() {
        assertTrue(CheckVerifyUtils.isChinaPhoneLegal("18217101802"));
        assertFalse(CheckVerifyUtils.isChinaPhoneLegal("1234"));
        assertFalse(CheckVerifyUtils.isChinaPhoneLegal("abcdefghij"));
    }


    @Test
    public void testIsHKPhoneLegal() {
        assertTrue(CheckVerifyUtils.isHKPhoneLegal("56767676"));
        assertFalse(CheckVerifyUtils.isHKPhoneLegal("1234"));
        assertFalse(CheckVerifyUtils.isHKPhoneLegal("abcdefghij"));
    }



    @Test
    public void testIsAlphaNumeric() {
        assertTrue(CheckVerifyUtils.isNumeric("1213"));
        assertFalse(CheckVerifyUtils.isNumeric("abc!@#"));
    }

    @Test
    public void testCheckDECIMALSWhenValidDecimalThenTrue() {
        assertTrue(CheckVerifyUtils.checkDECIMALS("12.13"));
    }

    @Test
    public void testCheckDECIMALSWhenInvalidDecimalThenFalse() {
        assertFalse(CheckVerifyUtils.checkDECIMALS("12.abc"));
    }

    @Test
    public void testCheckDECIMALSWhenValidIntegerThenTrue() {
        assertTrue(CheckVerifyUtils.checkDECIMALS("1213"));
    }

    @Test
    public void testCheckDECIMALSWhenInvalidIntegerThenFalse() {
        assertFalse(CheckVerifyUtils.checkDECIMALS("abc"));
    }
}