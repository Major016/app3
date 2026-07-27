package cn.caijiajia.collectionmeasure.application.utils;

import junit.framework.TestCase;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Date;

public class NewDateUtilTest extends TestCase {

    public void testLocalDate2Date() {
    }

    public void testDate2LocalDate() {
        assert null != NewDateUtil.date2LocalDate(new Date());
    }

    public void testGetFirstDayOfMonth() {
        assert YearMonth.from(LocalDate.now()).atDay(1).isEqual(NewDateUtil.getFirstDayOfMonth(LocalDate.now()));
    }

    public void testGetLastDayOfMonth() {
        assert YearMonth.from(LocalDate.now()).atEndOfMonth().isEqual(NewDateUtil.getLastDayOfMonth(LocalDate.now()));
    }

    public void testGetFirstDayOfLastMonth() {
        assert YearMonth.from(LocalDate.now().minusMonths(1)).atDay(1).isEqual(NewDateUtil.getFirstDayOfLastMonth(LocalDate.now()));
    }

//    public void testGetLastDayOfLastMonth() {
//        assert YearMonth.from(LocalDate.now().minusMonths(1)).atEndOfMonth().isEqual(NewDateUtil.getLastDayOfLastMonth(LocalDate.now()));
//    }

}