package cn.caijiajia.themis.application.utils;

import org.junit.Assert;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * @author
 */
public class NewDateUtilTest {

    @Test
    public void testLocalDate2Date() throws Exception {
        Date result = NewDateUtil.localDate2Date(LocalDate.of(2025, Month.JANUARY, 3));
        Assert.assertEquals(new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime(), result);
    }

    @Test
    public void testLocalDateTime2Date() throws Exception {
        Date result = NewDateUtil.localDateTime2Date(LocalDateTime.of(2025, Month.JANUARY, 3, 14, 3, 56));
        Assert.assertEquals(new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime(), result);
    }

    @Test
    public void testDate2LocalDate() throws Exception {
        LocalDate result = NewDateUtil.date2LocalDate(new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime());
        Assert.assertEquals(LocalDate.of(2025, Month.JANUARY, 3), result);
    }

    @Test
    public void testDate2LocalDateTime() throws Exception {
        LocalDateTime result = NewDateUtil.date2LocalDateTime(new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime());
        Assert.assertEquals(LocalDateTime.of(2025, Month.JANUARY, 3, 14, 3, 56), result);
    }

    @Test
    public void testGetFirstDayOfMonth() throws Exception {
        LocalDate result = NewDateUtil.getFirstDayOfMonth(LocalDate.of(2025, Month.JANUARY, 3));
        Assert.assertEquals(LocalDate.of(2025, Month.JANUARY, 3), result);
    }

    @Test
    public void testGetLastDayOfMonth() throws Exception {
        LocalDate result = NewDateUtil.getLastDayOfMonth(LocalDate.of(2025, Month.JANUARY, 3));
        Assert.assertEquals(LocalDate.of(2025, Month.JANUARY, 3), result);
    }

    @Test
    public void testGetFirstDayOfLastMonth() throws Exception {
        LocalDate result = NewDateUtil.getFirstDayOfLastMonth(LocalDate.of(2025, Month.JANUARY, 3));
        Assert.assertEquals(LocalDate.of(2025, Month.JANUARY, 3), result);
    }

    @Test
    public void testGetLastDayOfLastMonth() throws Exception {
        LocalDate result = NewDateUtil.getLastDayOfLastMonth(LocalDate.of(2025, Month.JANUARY, 3));
        Assert.assertEquals(LocalDate.of(2025, Month.JANUARY, 3), result);
    }

    @Test
    public void testDateDiff() throws Exception {
        int result = NewDateUtil.dateDiff(new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime(), new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime());
        Assert.assertEquals(0, result);
    }

    @Test
    public void testTruncateDate() throws Exception {
        Date result = NewDateUtil.truncateDate(new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime());
        Assert.assertEquals(new GregorianCalendar(2025, Calendar.JANUARY, 3, 14, 3).getTime(), result);
    }

    @Test
    public void testGetTodayStart() throws Exception {
        Date result = NewDateUtil.getTodayStart();
        assert result != null;
    }

    @Test
    public void testGetNextDayStart() throws Exception {
        Date result = NewDateUtil.getNextDayStart();
        assert result != null;
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme