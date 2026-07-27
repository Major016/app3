package cn.fintecher.fplms.service.utils;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class INameConvertEnumUtilsTest {

    enum TestEnum {
        TEST1, TEST2
    }

    @Test
    public void testConvertToEnumWhenValidStringThenReturnEnum() {
        // Arrange
        Class<TestEnum> clazz = TestEnum.class;
        String enumName = "TEST1";

        // Act
        TestEnum result = INameConvertEnumUtils.convertToEnum(clazz, enumName);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(TestEnum.TEST1, result);
    }

    @Test
    public void testConvertToEnumWhenInvalidStringThenReturnNull() {
        // Arrange
        Class<TestEnum> clazz = TestEnum.class;
        String enumName = "INVALID";

        // Act
        TestEnum result = INameConvertEnumUtils.convertToEnum(clazz, enumName);

        // Assert
        Assert.assertNull(result);
    }

    @Test
    public void testConvertToEnumWhenNullStringThenReturnNull() {
        // Arrange
        Class<TestEnum> clazz = TestEnum.class;
        String enumName = null;

        // Act
        TestEnum result = INameConvertEnumUtils.convertToEnum(clazz, enumName);

        // Assert
        Assert.assertNull(result);
    }

    @Test
    public void testConvertToEnumWhenEmptyStringThenReturnNull() {
        // Arrange
        Class<TestEnum> clazz = TestEnum.class;
        String enumName = "";

        // Act
        TestEnum result = INameConvertEnumUtils.convertToEnum(clazz, enumName);

        // Assert
        Assert.assertNull(result);
    }
}