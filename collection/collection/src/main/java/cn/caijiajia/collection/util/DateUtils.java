package cn.caijiajia.collection.util;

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
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class DateUtils {

    public static final String YMD = "yyyyMMdd";
    public static final String YM = "yyyyMM";
    public static final String YMD2 = "yyyy-MM-dd";
    public static final String YMD3 = "yyyy/MM/dd";
    public static final String YMDHMS = "yyyyMMddHHmmss";
    public static final String YMDHMS2 = "yyyy-MM-dd HH:mm:ss";
    public static final DateTimeFormatter YMD_FORMATTER = DateTimeFormat.forPattern(YMD);
    public static final DateTimeFormatter YMD_FORMATTER2 = DateTimeFormat.forPattern(YMD2);
    public static final DateTimeFormatter YMD_FORMATTER3 = DateTimeFormat.forPattern(YMD3);
    public static final DateTimeFormatter YMDHMSS_FORMATTER = DateTimeFormat.forPattern(YMDHMS);
    public static final DateTimeFormatter YMDHMSS_FORMATTER2 = DateTimeFormat.forPattern(YMDHMS2);

    public static Date getExecuteDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateTime.parse(dateStr, YMDHMSS_FORMATTER).toDate();
        }
        return DateTime.now().withTimeAtStartOfDay().toDate();
    }

    public static Date getExecuteDate(String dateStr, DateTimeFormatter formatter) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateTime.parse(dateStr, formatter).toDate();
        }
        return DateTime.now().withTimeAtStartOfDay().toDate();
    }

    public static String convert2Str(Date date) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(YMD);
        return formatter.format(date);
    }

    public static String convert2Str(Date date, String formatterStr) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(formatterStr);
        return formatter.format(date);
    }

    public static Date getTimeAtEndOfDay(Date date) {
        return new DateTime(date).withHourOfDay(23).withMinuteOfHour(59).withSecondOfMinute(59).toDate();
    }

    public static Date getTimeAtStartOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay().toDate();
    }

    public static Date parseDateTime(String dateStr, String formatter) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateTime.parse(dateStr, DateTimeFormat.forPattern(formatter)).toDate();
        }
        return null;

    }

    public static boolean equalYear(Date date1, Date date2) {
        Calendar calendar1 = Calendar.getInstance();
        calendar1.setTime(date1);
        Calendar calendar2 = Calendar.getInstance();
        calendar2.setTime(date2);
        return calendar1.get(Calendar.YEAR) == calendar2.get(Calendar.YEAR);
    }

    public static boolean equalDay(Date d1, Date d2) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(d1);
        c2.setTime(d2);
        return (c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)) && (c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH))
                && (c1.get(Calendar.DAY_OF_MONTH) == c2.get(Calendar.DAY_OF_MONTH));
    }

    public static int daysOfTwo(Date maxDate, Date minDate) {
        // 安全检查
        if (maxDate == null || minDate == null) {
            throw new IllegalArgumentException("date is null, check it again");
        }
        // 根据相差的毫秒数计算
        return (int) ((maxDate.getTime() - minDate.getTime()) / (24 * 3600 * 1000));
    }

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

    public static LocalDate date2LocalDate(Date date) {
        if (null == date) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * 获取要拉取文件的指定日期
     */
    public static Date getAssignDate(String externalDataStr) {
        if (StringUtils.isBlank(externalDataStr)) {
            return LocalDateTime.now().minusDays(1).toDate();
        } else {
            return DateTime.parse(externalDataStr, YMD_FORMATTER2).toDate();
        }
    }

    public static Date getAssignDateWithMinus(String externalDataStr, int MinusDays) {
        if (StringUtils.isBlank(externalDataStr)) {
            return LocalDateTime.now().minusDays(MinusDays).toDate();
        } else {
            return DateTime.parse(externalDataStr, YMD_FORMATTER2).toDate();
        }
    }

    /**
     * 获取要拉取文件的指定日期集合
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

    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.YEAR) + "年" + (calendar.get(Calendar.MONTH) + 1) + "月"
                + calendar.get(Calendar.DATE) + "日";
    }

    public static Date currentDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }

    /**
     * localDateTime转化Date
     *
     * @param localDateTime localDateTime
     * @return Date
     */
    public static Date localDateTime2Date(java.time.LocalDateTime localDateTime) {
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * 指定时间
     * @param date   date
     * @param hour   hour
     * @param minute minute
     * @param second second
     * @return Date
     */
    public static Date specifyDate(Date date, int hour, int minute, int second) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, second);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static void main(String[] args) {

        System.out.println(getTimeRangeByAssignDate("2020-07-26"));
        System.out.println(formatDate(new Date()));

    }

    /**
     * 获取时间差(暂时只返回毫秒，后面会再优化为可返回其他时间单位)
     * @param date1   date1
     * @param date2   date2
     * @return Long
     */
    public static Long getTimeDifference(Date date1, Date date2) {
        if(date1 == null || date2 == null){
            return null;
        }
        return Math.abs(date1.getTime() - date2.getTime());
    }

    /**
     * 获取当月第一天
     *
     * @return Date
     */
    public static Date getFirstDayOfMonth() {
        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 获取当月第一天
        LocalDate firstDayOfMonth = currentDate.withDayOfMonth(1);
        // 设置时间为 0 点 0 分 0 秒
        return Date.from(firstDayOfMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * long 转 date
     *
     * @param date date
     * @return Date
     */
    public static Date longConvertDate(Long date) {
        if (date == null) {
            return null;
        }
        return (new DateTime(date)).toDate();

    }

}
