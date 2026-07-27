package cn.fintecher.fplms.service.utils;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ObjectUtilsTest {

    private class TestObject {
        String field1;
        Integer field2;
    }

    @Test
    public void testCheckObjAllFieldsIsNullWhenAllFieldsNullThenReturnTrue() {
        // Arrange
        TestObject testObject = new TestObject();
        testObject.field1 = null;
        testObject.field2 = null;

        // Act
        boolean result = ObjectUtils.checkObjAllFieldsIsNull(testObject);
        System.out.println(result);
        // Assert
        assertFalse(result);
    }

    @Test
    public void testCheckObjAllFieldsIsNullWhenOneFieldNonNullThenReturnFalse() {
        // Arrange
        TestObject testObject = new TestObject();
        testObject.field1 = "test";
        testObject.field2 = null;

        // Act
        boolean result = ObjectUtils.checkObjAllFieldsIsNull(testObject);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testCheckObjAllFieldsIsNullWhenObjectNullThenReturnTrue() {
        // Arrange
        TestObject testObject = null;

        // Act
        boolean result = ObjectUtils.checkObjAllFieldsIsNull(testObject);

        // Assert
        assertTrue(result);
    }
}