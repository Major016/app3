package cn.fintecher.fplms.service.utils;

import org.junit.Assert;
import org.junit.Test;

public class TimeUtilsTest {

    @Test
    public void testSecondsToTimeWhenTypicalValueThenCorrectTime() {
        // Arrange
        int seconds = 3661;

        // Act
        String result = TimeUtils.secondsToTime(seconds);

        // Assert
        Assert.assertEquals("01:01:01", result);
    }

    @Test
    public void testSecondsToTimeWhenMinValueThenZeroTime() {
        // Arrange
        int seconds = 0;

        // Act
        String result = TimeUtils.secondsToTime(seconds);

        // Assert
        Assert.assertEquals("00:00:00", result);
    }

    @Test
    public void testSecondsToTimeWhenLargeValueThenCorrectTime() {
        // Arrange
        int seconds = 36000;

        // Act
        String result = TimeUtils.secondsToTime(seconds);

        // Assert
        Assert.assertEquals("10:00:00", result);
    }
}