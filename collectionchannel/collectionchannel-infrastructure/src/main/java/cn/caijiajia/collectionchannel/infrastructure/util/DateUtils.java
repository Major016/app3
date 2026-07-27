package cn.caijiajia.collectionchannel.infrastructure.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.base.Preconditions;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.LocalDateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * The type Date utils.
 */
public class DateUtils {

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
     * The constant YMDHMS.
     */
    public static final String YMDHMS = "yyyyMMddHHmmss";
    /**
     * The constant YMDHMS2.
     */
    public static final String YMDHMS2 = "yyyy-MM-dd HH:mm:ss";
    /**
     * The constant YMD_FORMATTER.
     */
    public static final DateTimeFormatter YMD_FORMATTER = DateTimeFormat.forPattern(YMD);
    /**
     * The constant YMD_FORMATTER2.
     */
    public static final DateTimeFormatter YMD_FORMATTER2 = DateTimeFormat.forPattern(YMD2);
    /**
     * The constant YMD_FORMATTER3.
     */
    public static final DateTimeFormatter YMD_FORMATTER3 = DateTimeFormat.forPattern(YMD3);
    /**
     * The constant YMDHMSS_FORMATTER.
     */
    public static final DateTimeFormatter YMDHMSS_FORMATTER = DateTimeFormat.forPattern(YMDHMS);
    /**
     * The constant YMDHMSS_FORMATTER2.
     */
    public static final DateTimeFormatter YMDHMSS_FORMATTER2 = DateTimeFormat.forPattern(YMDHMS2);

    /**
     * 格式化日期
     *
     * @param input   input
     * @param pattern pattern
     * @return String string
     */
    public static String formatDate(Date input, String pattern) {
        if (input == null) {
            return null;
        }
        java.time.LocalDateTime localDateTime = input.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        return java.time.format.DateTimeFormatter.ofPattern(pattern).format(localDateTime);
    }

    /**
     * Gets execute date.
     *
     * @param dateStr the date str
     * @return the execute date
     */
    public static Date getExecuteDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateTime.parse(dateStr, YMDHMSS_FORMATTER).toDate();
        }
        return DateTime.now().withTimeAtStartOfDay().toDate();
    }

    /**
     * Gets execute date.
     *
     * @param dateStr   the date str
     * @param formatter the formatter
     * @return the execute date
     */
    public static Date getExecuteDate(String dateStr, DateTimeFormatter formatter) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateTime.parse(dateStr, formatter).toDate();
        }
        return DateTime.now().withTimeAtStartOfDay().toDate();
    }

    /**
     * Convert 2 str string.
     *
     * @param date the date
     * @return the string
     */
    public static String convert2Str(Date date) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(YMD);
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
        if (date == null) {
            return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat(formatterStr);
        return formatter.format(date);
    }

    /**
     * Gets time at end of day.
     *
     * @param date the date
     * @return the time at end of day
     */
    public static Date getTimeAtEndOfDay(Date date) {
        return new DateTime(date).withHourOfDay(23).withMinuteOfHour(59).withSecondOfMinute(59).toDate();
    }

    /**
     * Gets time at start of day.
     *
     * @param date the date
     * @return the time at start of day
     */
    public static Date getTimeAtStartOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay().toDate();
    }

    /**
     * Parse date time date.
     *
     * @param dateStr   the date str
     * @param formatter the formatter
     * @return the date
     */
    public static Date parseDateTime(String dateStr, String formatter) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateTime.parse(dateStr, DateTimeFormat.forPattern(formatter)).toDate();
        }
        return null;

    }

    /**
     * Equal year boolean.
     *
     * @param date1 the date 1
     * @param date2 the date 2
     * @return the boolean
     */
    public static boolean equalYear(Date date1, Date date2) {
        Calendar calendar1 = Calendar.getInstance();
        calendar1.setTime(date1);
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTime(date2);
        return calendar1.get(Calendar.YEAR) == calendar2.get(Calendar.YEAR);
    }

    /**
     * Equal day boolean.
     *
     * @param d1 the d 1
     * @param d2 the d 2
     * @return the boolean
     */
    public static boolean equalDay(Date d1, Date d2) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(d1);
        c2.setTime(d2);
        return (c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)) && (c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH))
                && (c1.get(Calendar.DAY_OF_MONTH) == c2.get(Calendar.DAY_OF_MONTH));
    }

    /**
     * Days of two int.
     *
     * @param maxDate the max date
     * @param minDate the min date
     * @return the int
     */
    public static int daysOfTwo(Date maxDate, Date minDate) {
        // 安全检查
        if (maxDate == null || minDate == null) {
            throw new IllegalArgumentException("date is null, check it again");
        }
        // 根据相差的毫秒数计算
        return (int) ((maxDate.getTime() - minDate.getTime()) / (24 * 3600 * 1000));
    }

    /**
     * Days bt int.
     *
     * @param maxDate the max date
     * @param minDate the min date
     * @return the int
     */
// 只做天的差
    public static int daysBt(Date maxDate, Date minDate) {
        // 安全检查
        if (maxDate == null || minDate == null) {
            throw new IllegalArgumentException("date is null, check it again");
        }

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

        String maxDateStr = format.format(maxDate);
        String minDateStr = format.format(minDate);

        // 根据相差的毫秒数计算
        try {
            return (int) (
                    (format.parse(maxDateStr).getTime() - format.parse(minDateStr).getTime()) / (
                            24 * 3600 * 1000));
        } catch (ParseException e) {
            throw new CjjServerException(e);
        }
    }

    /**
     * 获取指定时间n个小时整点时间
     *
     * @param date      the date
     * @param n         the n
     * @param direction the direction
     * @return the hour time
     */
    public static Date getHourTime(Date date, int n, String direction) {
        Calendar ca = Calendar.getInstance();
        ca.setTime(date);
        ca.set(Calendar.MINUTE, 0);
        ca.set(Calendar.SECOND, 0);
        switch (direction) {
            case "+":
                ca.set(Calendar.HOUR_OF_DAY, ca.get(Calendar.HOUR_OF_DAY) + n);
                break;
            case "-":
                ca.set(Calendar.HOUR_OF_DAY, ca.get(Calendar.HOUR_OF_DAY) - n);
                break;
            case "=":
                ca.set(Calendar.HOUR_OF_DAY, ca.get(Calendar.HOUR_OF_DAY));
                break;
            default:
                ca.set(Calendar.HOUR_OF_DAY, ca.get(Calendar.HOUR_OF_DAY));
        }

        date = ca.getTime();
        return date;
    }

    /**
     * Date 2 local date local date.
     *
     * @param date the date
     * @return the local date
     */
    public static LocalDate date2LocalDate(Date date) {
        if (null == date) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * 获取要拉取文件的指定日期
     *
     * @param externalDataStr the external data str
     * @return the assign date
     */
    public static Date getAssignDate(String externalDataStr) {
        if (StringUtils.isBlank(externalDataStr)) {
            return LocalDateTime.now().minusDays(1).toDate();
        } else {
            return DateTime.parse(externalDataStr, YMD_FORMATTER2).toDate();
        }
    }

    /**
     * Gets assign date with minus.
     *
     * @param externalDataStr the external data str
     * @param MinusDays       the minus days
     * @return the assign date with minus
     */
    public static Date getAssignDateWithMinus(String externalDataStr, int MinusDays) {
        if (StringUtils.isBlank(externalDataStr)) {
            return LocalDateTime.now().minusDays(MinusDays).toDate();
        } else {
            return DateTime.parse(externalDataStr, YMD_FORMATTER2).toDate();
        }
    }

    /**
     * 获取要拉取文件的指定日期集合
     *
     * @param externalDataStr the external data str
     * @return the assign dates
     */
    public static List<Date> getAssignDates(String externalDataStr) {
        List<Date> dateList = Lists.newArrayList();
        if (StringUtils.isBlank(externalDataStr)) {
            dateList.add(LocalDateTime.now().minusDays(1).toDate());
            return dateList;
        }

        List<String> splitToList = Splitter.on("~").splitToList(externalDataStr);
        switch (splitToList.size()) {
            case 1:
                dateList.add(DateTime.parse(externalDataStr, YMD_FORMATTER2).toDate());
                break;

            case 2:
                Date leftDate = DateTime.parse(splitToList.get(0), YMD_FORMATTER2).toDate();
                Date rightDate = DateTime.parse(splitToList.get(1), YMD_FORMATTER2).toDate();
                if (leftDate.after(rightDate)) {
                    throw new CjjClientException(500, "非法的日期范围：" + externalDataStr);
                }
                Integer subDays = DateUtils.daysBt(rightDate, leftDate);
                for (Integer i = 0; i <= subDays; i++) {
                    dateList.add(LocalDateTime.fromDateFields(leftDate).plusDays(i).toDate());
                }
                break;

            default:
                break;
        }

        return dateList;
    }

    /**
     * 获取指定日期集合
     * tr
     *
     * @param externalDataStr the external data str
     * @return the assign dates v 2
     */
    public static List<String> getAssignDatesV2(String externalDataStr) {
        List<String> dateList = Lists.newArrayList();
        if (StringUtils.isBlank(externalDataStr)) {
            dateList.add(DateTime.now().minusDays(1).toString(DateUtils.YMD));
            return dateList;
        }

        List<String> split = Splitter.on("~").splitToList(externalDataStr);
        switch (split.size()) {
            case 1:
                dateList.add(DateTime.parse(externalDataStr, YMD_FORMATTER).toString(DateUtils.YMD));
                break;

            case 2:
                Date leftDate = DateTime.parse(split.get(0), YMD_FORMATTER).toDate();
                Date rightDate = DateTime.parse(split.get(1), YMD_FORMATTER).toDate();
                if (leftDate.after(rightDate)) {
                    throw new CjjClientException(500, "非法的日期范围：" + externalDataStr);
                }
                Integer subDays = DateUtils.daysBt(rightDate, leftDate);
                for (Integer i = 0; i <= subDays; i++) {
                    dateList.add(LocalDateTime.fromDateFields(leftDate).plusDays(i).toString(DateUtils.YMD));
                }
                break;

            default:
                break;
        }

        return dateList;
    }

    /**
     * 根据输入日期找出查询的时间范围
     *
     * @param externalDataStr the external data str
     * @return the time range by assign date
     */
    public static Map<String, String> getTimeRangeByAssignDate(String externalDataStr) {
        Map<String, String> timeMap = Maps.newHashMapWithExpectedSize(2);

        String leftTime;
        String rightTime;
        Date executeDate;
        if (StringUtils.isNotBlank(externalDataStr)) {
            executeDate = DateTime.parse(externalDataStr, YMD_FORMATTER2).toDate();
            rightTime = convert2Str(getTimeAtEndOfDay(executeDate), YMDHMS2);

        } else {
            executeDate = DateTime.now().minusDays(1).toDate();
            rightTime = convert2Str(getTimeAtEndOfDay(DateTime.now().toDate()), YMDHMS2);
        }

        leftTime = convert2Str(getTimeAtStartOfDay(executeDate), YMDHMS2);

        timeMap.put("leftTime", leftTime);
        timeMap.put("rightTime", rightTime);

        return timeMap;
    }

    /**
     * Format date string.
     *
     * @param date the date
     * @return the string
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.YEAR) + "年" + (calendar.get(Calendar.MONTH) + 1) + "月"
                + calendar.get(Calendar.DATE) + "日";
    }

    /**
     * Current day date.
     *
     * @return the date
     */
    public static Date currentDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }


}
