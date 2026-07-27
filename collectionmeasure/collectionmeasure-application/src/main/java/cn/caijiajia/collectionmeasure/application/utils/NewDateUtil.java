package cn.caijiajia.collectionmeasure.application.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;

/**
 * NewDateUtil
 *
 * @author shijianpeng
 */
public class NewDateUtil {
    public static final String UUUUMMDD = "uuuuMMdd";
    public static final String UUUU_MM_DD = "uuuu-MM-dd";

    public static final String UUUUMMDDHHMMSS = "uuuuMMddHHmmss";
    public static final String UUUU_MM_DD_HH_MM_SS = "uuuu-MM-dd HH:mm:ss";
    public static final DateTimeFormatter UUUUMMDD_FORMATTER_STRICT = DateTimeFormatter.ofPattern(UUUUMMDD).withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter UUUU_MM_DD_FORMATTER_STRICT = DateTimeFormatter.ofPattern(UUUU_MM_DD).withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter UUUUMMDDHHMMSS_FORMATTER_STRICT = DateTimeFormatter.ofPattern(UUUUMMDDHHMMSS).withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter UUUU_MM_DD_HH_MM_SS_FORMATTER_STRICT = DateTimeFormatter.ofPattern(UUUU_MM_DD_HH_MM_SS).withResolverStyle(ResolverStyle.STRICT);

    /**
     * localDate2Date
     *
     * @param localDate localDate
     * @return Date
     */
    public static Date localDate2Date(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * date2LocalDate
     *
     * @param date date
     * @return LocalDate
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
     * @return LocalDateTime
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
     * @return LocalDate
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
     * @return LocalDate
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
     * @return LocalDate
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
     * @return LocalDate
     */
    public static LocalDate getLastDayOfLastMonth(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return localDate.with(TemporalAdjusters.lastDayOfMonth()).minusMonths(1);
    }

    /**
     * 获取LocalDate的指定日期
     *
     * @param localDate localDate
     * @param targetDay targetDay
     * @return LocalDate
     */
    public static LocalDate getTargetDayOfMonth(LocalDate localDate, Integer targetDay) {
        if (null == localDate) {
            return null;
        }
        return localDate.withDayOfMonth(targetDay);
    }

    /**
     * 获取上个月，这一天
     *
     * @param localDate localDate
     * @return LocalDate
     */
    public static LocalDate getLastMonth(LocalDate localDate) {
        if (null == localDate) {
            return null;
        }
        return localDate.minusMonths(1);
    }
}
