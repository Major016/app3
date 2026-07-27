package cn.caijiajia.themis.application.utils;

import cn.caijiajia.themis.domain.constant.Constants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.Date;

/**
 * NewDateUtil
 *
 * @author shijianpeng
 */
public class NewDateUtil {
    /**
     * The constant UUUUMMDD_FORMATTER_STRICT.
     */
    public static final DateTimeFormatter UUUUMMDD_FORMATTER_STRICT = DateTimeFormatter.ofPattern(Constants.UUUUMMDD).withResolverStyle(ResolverStyle.STRICT);
    /**
     * The constant UUUU_MM_DD_FORMATTER_STRICT.
     */
    public static final DateTimeFormatter UUUU_MM_DD_FORMATTER_STRICT = DateTimeFormatter.ofPattern(Constants.UUUU_MM_DD).withResolverStyle(ResolverStyle.STRICT);
    /**
     * The constant UUUUMMDDHHMMSS_FORMATTER_STRICT.
     */
    public static final DateTimeFormatter UUUUMMDDHHMMSS_FORMATTER_STRICT = DateTimeFormatter.ofPattern(Constants.UUUUMMDDHHMMSS).withResolverStyle(ResolverStyle.STRICT);
    /**
     * The constant UUUU_MM_DD_HH_MM_SS_FORMATTER_STRICT.
     */
    public static final DateTimeFormatter UUUU_MM_DD_HH_MM_SS_FORMATTER_STRICT = DateTimeFormatter.ofPattern(Constants.UUUU_MM_DD_HH_MM_SS).withResolverStyle(ResolverStyle.STRICT);
    /**
     * The constant UUUU_MM_DD_HH_MM_SS_SS_FORMATTER_STRICT.
     */
    public static final DateTimeFormatter UUUU_MM_DD_HH_MM_SS_SS_FORMATTER_STRICT = DateTimeFormatter.ofPattern(Constants.UUUU_MM_DD_HH_MM_SS_SS).withResolverStyle(ResolverStyle.SMART);
    /**
     * 一天的毫秒数
     */
    private final static int MILLIS_OF_DAY = 24 * 60 * 60 * 1000;

    /**
     * localDate2Date
     *
     * @param localDate localDate
     * @return Date date
     */
    public static Date localDate2Date(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }


    /**
     * localDateTime2Date
     *
     * @param localDateTime localDateTime
     * @return Date date
     */
    public static Date localDateTime2Date(LocalDateTime localDateTime) {
        if (null == localDateTime) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }


    /**
     * date2LocalDate
     *
     * @param date date
     * @return LocalDate local date
     */
    public static LocalDate date2LocalDate(Date date) {
        if (null == date) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * date2LocalDateTime
     *
     * @param date date
     * @return LocalDateTime local date time
     */
    public static LocalDateTime date2LocalDateTime(Date date) {
        if (null == date) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * getFirstDayOfMonth
     *
     * @param localDate localDate
     * @return LocalDate first day of month
     */
    public static LocalDate getFirstDayOfMonth(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return localDate.with(TemporalAdjusters.firstDayOfMonth());
    }

    /**
     * getLastDayOfMonth
     *
     * @param localDate localDate
     * @return LocalDate last day of month
     */
    public static LocalDate getLastDayOfMonth(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return localDate.with(TemporalAdjusters.lastDayOfMonth());
    }


    /**
     * getFirstDayOfLastMonth
     *
     * @param localDate localDate
     * @return LocalDate first day of last month
     */
    public static LocalDate getFirstDayOfLastMonth(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return localDate.with(TemporalAdjusters.firstDayOfMonth()).minusMonths(1);
    }

    /**
     * getLastDayOfLastMonth
     *
     * @param localDate localDate
     * @return LocalDate last day of last month
     */
    public static LocalDate getLastDayOfLastMonth(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return localDate.with(TemporalAdjusters.lastDayOfMonth()).minusMonths(1);
    }

    /**
     * 计算 两个日期的相差天数
     * 第一个日期 减去 第二个日期
     *
     * @param date1 the date1
     * @param date2 the date2
     * @return the Short
     */
    public static int dateDiff(Date date1, Date date2) {
        Date tempDate1 = truncateDate(date1);
        Date tempDate2 = truncateDate(date2);
        long defultMills = tempDate1.getTime() - tempDate2.getTime();
        return (int) (defultMills / MILLIS_OF_DAY);
    }

    /**
     * 清除日期的 时间相关字段（时，分，秒，毫秒）
     *
     * @param date the date
     * @return date
     */
    public static Date truncateDate(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 获取当日0点
     *
     * @return Date
     */
    public static Date getTodayStart() {
        // 获取当日日期
        LocalDate localDate = LocalDate.now();
        // 获取当日0点
        LocalDateTime localDateTime = LocalDateTime.of(localDate.getYear(), localDate.getMonth(), localDate.getDayOfMonth(), 0, 0, 0);
        // 转Date
        return localDateTime2Date(localDateTime);
    }

    /**
     * 获取次日0点
     *
     * @return Date
     */
    public static Date getNextDayStart() {
        // 获取当日日期
        LocalDate localDate = LocalDate.now();
        localDate = localDate.plusDays(1);
        // 获取当日0点
        LocalDateTime localDateTime = LocalDateTime.of(localDate.getYear(), localDate.getMonth(), localDate.getDayOfMonth(), 0, 0, 0);
        // 转Date
        return localDateTime2Date(localDateTime);
    }

}
