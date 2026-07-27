package cn.fintecher.fplms.service.utils;

import org.junit.Test;

import static org.junit.Assert.*;

public class AESUtilsTest {

    @Test
    public void testAESEncodeWhenInputStringThenReturnEncryptedString() {
        // Arrange
        String input = "Test String";
        String encodeRules = "Encode Rules";

        // Act
        String result = AESUtils.AESEncode(input, encodeRules);
        System.out.println(result);
        // Assert
        assertNotNull(result);
        assertNotEquals(input, result);
    }

    @Test
    public void testAESDecodeWithValidInput() {
        // Arrange
        String input = "Test String";
        String encodeRules = "Encode Rules";
        String encodedInput = AESUtils.AESEncode(input, encodeRules);

        // Act
        String result = AESUtils.AESDecode(encodedInput, encodeRules);
        System.out.println(result);
        // Assert
        assertNotNull(result);
        assertEquals(input, result);
    }

}