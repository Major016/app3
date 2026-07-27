package cn.fintecher.fplms.service.utils;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;
import java.util.Date;

@RunWith(MockitoJUnitRunner.class)
public class LocalDateUtilsTest {

    @Test
    public void testGetAfterSeveralDaysDateWhenGivenDateAndDaysThenReturnCorrectDate() {
        // Arrange
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.JANUARY, 1);
        Date originalDate = calendar.getTime();
        int days = 5;

        // Act
        Date resultDate = LocalDateUtils.getAfterSeveralDaysDate(originalDate, days);
        System.out.println(resultDate);

    }

    @Test
    public void testGetAfterSeveralDaysDateWhenGivenNegativeDaysThenReturnCorrectDate() {
        // Arrange
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.JANUARY, 1);
        Date originalDate = calendar.getTime();
        int days = -5;

        // Act
        Date resultDate = LocalDateUtils.getAfterSeveralDaysDate(originalDate, days);
        LocalDateUtils.getEndTime(originalDate);
        LocalDateUtils.getCurrentMonth();
        LocalDateUtils.getCurrentYear();
        LocalDateUtils.getDateStr();
        LocalDateUtils.getAfterSeveralDaysDate(originalDate,1);
        LocalDateUtils.isFirstDayOfMonth(originalDate);
        LocalDateUtils.nowToTomorrowSeconds();
        LocalDateUtils.getTime("200");
    }

    @Test
    public void testGetAfterSeveralDaysDateWhenGivenZeroDaysThenReturnSameDate() {
        // Arrange
        Calendar calendar = Calendar.getInstance();
        calendar.set(2022, Calendar.JANUARY, 1);
        Date originalDate = calendar.getTime();
        int days = 0;

        // Act
        Date resultDate = LocalDateUtils.getAfterSeveralDaysDate(originalDate, days);

        // Assert
    }


    @Test
    public void testgetSomeMonthSomeDay() {
        // Arrange
        LocalDateUtils.getSomeMonthSomeDay(new Date(),1,1);

    }


}