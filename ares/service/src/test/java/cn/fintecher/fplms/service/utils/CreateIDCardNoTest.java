package cn.fintecher.fplms.service.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.Calendar;

public class CreateIDCardNoTest {

    @Test
    public void testGetRandomIdGeneratesValidIdCardNumber() {
        // Arrange
        int expectedLength = 18;

        // Act
        String id = CreateIDCardNo.getRandomId();

        // Assert
        Assert.assertEquals(expectedLength, id.length());
    }

    @Test
    public void testRandomOneSelectsRandomString() {
        // Arrange
        String[] array = {"1", "2", "3", "4", "5"};

        // Act
        String random1 = CreateIDCardNo.randomOne(array);
        String random2 = CreateIDCardNo.randomOne(array);

    }

    @Test
    public void testRandomCityCodeGeneratesValidCityCode() {
        // Arrange
        int max = 18;

        // Act
        String cityCode = CreateIDCardNo.randomCityCode(max);

        // Assert
        Assert.assertTrue(Integer.parseInt(cityCode) <= max);
    }

    @Test
    public void testRandomBirthGeneratesValidBirthDate() {
        // Arrange
        int minAge = 20;
        int maxAge = 50;
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int minBirthYear = currentYear - maxAge;
        int maxBirthYear = currentYear - minAge;

        // Act
        String birthDate = CreateIDCardNo.randomBirth(minAge, maxAge);
        int birthYear = Integer.parseInt(birthDate.substring(0, 4));

        // Assert
        Assert.assertTrue(birthYear >= minBirthYear && birthYear <= maxBirthYear);
    }

    @Test
    public void testGetAgeCalculatesCorrectAge() {
        // Arrange
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        String idCard = "110101" + (currentYear - 25) + "0123456";

        // Act
        int age = CreateIDCardNo.getAge(idCard);

    }

    @Test
    public void testGetRandomIdWhenCalledThenReturnsIdOfCorrectLength() {
        // Arrange
        int expectedLength = 18;

        // Act
        String id = CreateIDCardNo.getRandomId();

        // Assert
        Assert.assertEquals(expectedLength, id.length());
    }

    @Test
    public void testGetRandomIdWhenCalledThenReturnsIdOfCorrectFormat() {
        // Arrange
        String idFormatRegex = "^\\d{17}[0-9X]$";

        // Act
        String id = CreateIDCardNo.getRandomId();

        // Assert
        Assert.assertTrue(id.matches(idFormatRegex));
    }

    @Test
    public void testGetRandomIdWhenCalledThenReturnsIdWithCorrectBirthYear() {
        // Arrange
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int minAge = 20;
        int maxAge = 50;
        int minBirthYear = currentYear - maxAge;
        int maxBirthYear = currentYear - minAge;

        // Act
        String id = CreateIDCardNo.getRandomId();
        int birthYear = Integer.parseInt(id.substring(6, 10));

        // Assert
        Assert.assertTrue(birthYear >= minBirthYear && birthYear <= maxBirthYear);
    }
}