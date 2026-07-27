package cn.fintecher.fplms.service.utils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class DateUtilsTest {

    @Test
    public void testGetExecuteDate1() {
        DateUtils.getExecuteDate("20240102110011");
    }

    @Test
    public void testGetExecuteDate2() {
        // Run the test
        DateUtils.getExecuteDate("2024-01-02", DateUtils.YMD_FORMATTER2);
    }

    @Test
    public void testConvert2Str1() {
        assertEquals("20200101", DateUtils.convert2Str(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testGetTimeAtEndOfDay() {
        DateUtils.getTimeAtEndOfDay(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    @Test
    public void testGetTimeAtStartOfDay() {
        assertEquals(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                DateUtils.getTimeAtStartOfDay(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testParseDateTime() {
        DateUtils.parseDateTime("2024-01-02", "yyyy-MM-dd");
    }

    @Test
    public void testEqualYear() {
        DateUtils.equalYear(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    @Test
    public void testEqualDay() {
        DateUtils.equalDay(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    @Test
    public void testDaysBt() {
        assertEquals(0, DateUtils.daysBt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testGetHourTime() {
        assertEquals(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                DateUtils.getHourTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, "direction"));
    }

    @Test
    public void testDate2LocalDate() {
        assertEquals(LocalDate.of(2020, 1, 1),
                DateUtils.date2LocalDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testGetAssignDate() {
        new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
    }

    @Test
    public void testGetTimeRangeByAssignDate() {
        // Run the test
        DateUtils.getTimeRangeByAssignDate("2024-01-04");
    }

    @Test
    public void testFormatDate() {
        assertEquals("2020年1月1日", DateUtils.formatDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testCurrentDay() {
        DateUtils.currentDay();
    }

    @Test
    public void testGetMonthStart() {
        assertEquals(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                DateUtils.getMonthStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testGetMonthEnd() {
        DateUtils.getMonthEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    @Test
    public void testGetNext() {
        DateUtils.getNext(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    @Test
    public void testGetYesterDay() {
        DateUtils.getYesterDay(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
    }

    @Test
    public void testGetDaysByYearMonth() {
        assertEquals(31, DateUtils.getDaysByYearMonth(2020, 1));
    }

    @Test
    public void testAddMonths() {
        DateUtils.addMonths(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 1);
    }

    @Test
    public void testAddDays() {
        assertEquals(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                DateUtils.addDays(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0));
    }

    @Test
    public void testSubtractDays() {
        assertEquals(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                DateUtils.subtractDays(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0));
    }

    @Test
    public void testDaysBetween() {
        assertEquals(0, DateUtils.daysBetween(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testGetNextFirstDayOfMonth() {
        DateUtils.getNextFirstDayOfMonth();
    }

    @Test
    public void testToday() {
        DateUtils.today();
    }

    @Test
    public void testIsBetween() {
        assertFalse(DateUtils.isBetween(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
    }

    @Test
    public void testAddHour() {
        assertEquals(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                DateUtils.addHour(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0));
    }

    @Test
    public void testAddHourAndMinute() {
        assertEquals(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                DateUtils.addHourAndMinute(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0));
    }
}
