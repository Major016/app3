package cn.caijiajia.themis.application.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Date;

class NewDateUtilTest {
    @Test
    void testLocalDate2Date() {
        LocalDate localDate = LocalDate.of(2021, Month.JANUARY, 1);
        Date date = NewDateUtil.localDate2Date(localDate);
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = formatter.format(date);
        Assertions.assertEquals("2021-01-01", formattedDate);
    }

    @Test
    void testLocalDateTime2Date() {
        LocalDateTime localDateTime = LocalDateTime.of(2021, Month.JANUARY, 1, 12, 30, 0);
        Date date = NewDateUtil.localDateTime2Date(localDateTime);
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedDate = formatter.format(date);
        Assertions.assertEquals("2021-01-01 12:30:00", formattedDate);
    }

    @Test
    void testDate2LocalDate() {
        Date date = new Date(1610534400000L); // 2021-01-13
        LocalDate localDate = NewDateUtil.date2LocalDate(date);
        Assertions.assertEquals(2021, localDate.getYear());
        Assertions.assertEquals(Month.JANUARY, localDate.getMonth());
        Assertions.assertEquals(13, localDate.getDayOfMonth());
    }

    @Test
    void testDate2LocalDateTime() {
        Date date = new Date(1610534400000L); // 2021-01-13
        LocalDateTime localDateTime = NewDateUtil.date2LocalDateTime(date);
        Assertions.assertEquals(2021, localDateTime.getYear());
        Assertions.assertEquals(Month.JANUARY, localDateTime.getMonth());
        Assertions.assertEquals(13, localDateTime.getDayOfMonth());
        Assertions.assertEquals(18, localDateTime.getHour());
        Assertions.assertEquals(40, localDateTime.getMinute());
        Assertions.assertEquals(0, localDateTime.getSecond());
    }

    @Test
    void testGetFirstDayOfMonth() {
        LocalDate localDate = LocalDate.of(2021, Month.JANUARY, 15);
        LocalDate firstDayOfMonth = NewDateUtil.getFirstDayOfMonth(localDate);
        Assertions.assertEquals(2021, firstDayOfMonth.getYear());
        Assertions.assertEquals(Month.JANUARY, firstDayOfMonth.getMonth());
        Assertions.assertEquals(1, firstDayOfMonth.getDayOfMonth());
    }

    @Test
    void testGetLastDayOfMonth() {
        LocalDate localDate = LocalDate.of(2021, Month.JANUARY, 15);
        LocalDate lastDayOfMonth = NewDateUtil.getLastDayOfMonth(localDate);
        Assertions.assertEquals(2021, lastDayOfMonth.getYear());
        Assertions.assertEquals(Month.JANUARY, lastDayOfMonth.getMonth());
        Assertions.assertEquals(31, lastDayOfMonth.getDayOfMonth());
    }

    @Test
    void testGetFirstDayOfLastMonth() {
        LocalDate localDate = LocalDate.of(2021, Month.JANUARY, 15);
        LocalDate firstDayOfLastMonth = NewDateUtil.getFirstDayOfLastMonth(localDate);
        Assertions.assertEquals(2020, firstDayOfLastMonth.getYear());
        Assertions.assertEquals(Month.DECEMBER, firstDayOfLastMonth.getMonth());
        Assertions.assertEquals(1, firstDayOfLastMonth.getDayOfMonth());
    }

    @Test
    void testGetLastDayOfLastMonth() {
        LocalDate localDate = LocalDate.of(2021, Month.JANUARY, 15);
        LocalDate lastDayOfLastMonth = NewDateUtil.getLastDayOfLastMonth(localDate);
        Assertions.assertEquals(2020, lastDayOfLastMonth.getYear());
        Assertions.assertEquals(Month.DECEMBER, lastDayOfLastMonth.getMonth());
        Assertions.assertEquals(31, lastDayOfLastMonth.getDayOfMonth());
    }
}