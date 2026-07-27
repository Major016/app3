package cn.caijiajia.themis.application.utils;

import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Objects;

/**
 * OldDateUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class OldDateUtil {
    /**
     * The constant YMD.
     */
    public static final String YMD = "yyyyMMdd";
    /**
     * The constant YMD2.
     */
    public static final String YMD2 = "yyyy-MM-dd";
    /**
     * The constant YMD3.
     */
    public static final String YMD3 = "yyyy/MM/dd";
    /**
     * The constant YMD4.
     */
    public static final String YMD4 = "yyyy年MM月dd日";
    /**
     * The constant YMDHMS.
     */
    public static final String YMDHMS = "yyyyMMddHHmmss";
    /**
     * The constant YMDHMS2.
     */
    public static final String YMDHMS2 = "yyyy-MM-dd HH:mm:ss";
    /**
     * The constant YYYY_MM_DD_HH_MM_SS.
     */
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    /**
     * The constant YM.
     */
    public static final String YM = "yyyyMM";
    /**
     * The constant YMD01.
     */
    public static final String YMD01 = "yyyy-MM-01";

    /**
     * The constant YYYY.
     */
    public static final String YYYY = "yyyy";
    /**
     * The constant MM.
     */
    public static final String MM = "MM";
    /**
     * The constant DD.
     */
    public static final String DD = "dd";


    /**
     * Subtract days date.
     *
     * @param date the date
     * @param days the days
     * @return the date
     */
    public static Date subtractDays(Date date, int days) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(date);
        gregorianCalendar.add(Calendar.DATE, -days);
        return gregorianCalendar.getTime();
    }

    /**
     * 转化时间
     *
     * @param date date
     * @return String string
     */
    public static String format(Date date) {
        return format(date, YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 转化时间
     *
     * @param date    date
     * @param pattern pattern
     * @return String string
     */
    public static String format(Date date, String pattern) {
        return DateTimeFormatter.
                ofPattern(pattern)
                .format(LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()));
    }


    /**
     * Convert 2 str string.
     *
     * @param date the date
     * @return the string
     */
    public static String convert2Str(Date date) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(YMDHMS);
        return formatter.format(date);
    }

    /**
     * Convert 2 str string.
     *
     * @param date         the date
     * @param formatterStr the formatter str
     * @return the string
     */
    public static String convert2Str(Date date, String formatterStr) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(formatterStr);
        return formatter.format(date);
    }

    /**
     * 获取下一个月份最后一天
     *
     * @return the next month max date
     */
    public static String getNextMonthMaxDate() {
        SimpleDateFormat dft = new SimpleDateFormat(YMD2);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

        return dft.format(calendar.getTime());
    }

    /**
     * 获取下一个月份第一天
     *
     * @return the next month first date
     */
    public static String getNextMonthFirstDate() {
        SimpleDateFormat dft = new SimpleDateFormat(YMD01);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

        return dft.format(calendar.getTime());
    }

    /**
     * 获取本月最后一天
     *
     * @return the current month max date
     */
    public static String getCurrentMonthMaxDate() {
        SimpleDateFormat dft = new SimpleDateFormat(YMD2);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

        return dft.format(calendar.getTime());
    }

    /**
     * Days between int.
     *
     * @param smdate the smdate
     * @param bdate  the bdate
     * @return int
     */
    public static int daysBetween(Date smdate, Date bdate) {
        if (Objects.isNull(smdate) || Objects.isNull(bdate)) {
            return 0;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            smdate = sdf.parse(sdf.format(smdate));
            bdate = sdf.parse(sdf.format(bdate));
            Calendar cal = Calendar.getInstance();
            cal.setTime(smdate);
            long time1 = cal.getTimeInMillis();
            cal.setTime(bdate);
            long time2 = cal.getTimeInMillis();
            long between_days = (time2 - time1) / (1000 * 3600 * 24);

            return Integer.parseInt(String.valueOf(between_days));
        } catch (ParseException e) {
            log.error("日期解析异常,e={}", e);
            return 0;
        }
    }


    /**
     * Convert 2 date date.
     *
     * @param dateStr      the date str
     * @param formatterStr the formatter str
     * @return the date
     */
    public static Date convert2Date(String dateStr, String formatterStr) {
        SimpleDateFormat formatter = new SimpleDateFormat(formatterStr);
        Date date = null;
        try {
            date = formatter.parse(dateStr);
        } catch (Exception e) {
            log.error("时间格式错误");
        }
        return date;
    }

    /**
     * Add days date.
     *
     * @param date the date
     * @param days the days
     * @return the date
     */
    public static Date addDays(Date date, int days) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(date);
        gregorianCalendar.add(Calendar.DATE, days);
        return gregorianCalendar.getTime();
    }

    /**
     * 获取当前日期
     *
     * @return current date
     */
    public static String getCurrentDate() {
        return convert2Str(new Date(), YMD2);
    }

    /**
     * 获取当前日期 Date 类型
     *
     * @return now date
     */
    public static Date getNowDate() {
        LocalDate nowLocalDate = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = nowLocalDate.atStartOfDay().atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取当前时间
     *
     * @return now local date time
     */
    public static LocalDateTime getNowLocalDateTime() {
        return LocalDateTime.now();
    }

    /**
     * 取最小
     *
     * @param date1 date1
     * @param date2 date2
     * @return Date date
     */
    public static Date min(Date date1, Date date2) {
        return (date1.compareTo(date2) <= 0) ? date1 : date2;
    }

    /**
     * 取最大
     *
     * @param date1 date1
     * @param date2 date2
     * @return Date date
     */
    public static Date max(Date date1, Date date2) {
        return (date1.compareTo(date2) >= 0) ? date1 : date2;
    }

    /**
     * 获取当天剩余时间
     * @param date date
     * @return Long
     */
    public static Long remainderTodayTime(Date date){
        long time = date.getTime();

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        long endTime =  calendar.getTime().getTime();

        return endTime - time;
    }

    /**
     * 获取当天结束的时间（精确到秒）
     *
     * @param date Date
     * @return Date
     */
    public static Date getTimeAtEndOfDay(Date date) {
        return new DateTime(date).withHourOfDay(23).withMinuteOfHour(59).withSecondOfMinute(59).withMillisOfSecond(0).toDate();
    }
}
