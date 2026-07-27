package cn.caijiajia.collectioncore.util;


import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Created by duanchengmin
 */
public class DateUtil {

    public static final String TIME_REGEX = "^|((([0-9]{3}[1-9]|[0-9]{2}[1-9][0-9]{1}|[0-9]{1}[1-9][0-9]{2}|[1-9][0-9]{3})-(((0[13578]|1[02])-(0[1-9]|[12][0-9]|3[01]))|((0[469]|11)-(0[1-9]|[12][0-9]|30))|(02-(0[1-9]|[1][0-9]|2[0-8]))))|((([0-9]{2})(0[48]|[2468][048]|[13579][26])|((0[48]|[2468][048]|[3579][26])00))-02-29))\\s+([0-1]?[0-9]|2[0-3]):([0-5][0-9]):([0-5][0-9])$";

    public static final String DATETIME_CN_FORMAT = "yyyy年MM月dd日";

    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public final static String DATE_FORMAT = "yyyy-MM-dd";

    public static final String TIME_FORMAT = "HH:mm:ss";

    public static final String UTC_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'";

    /**
     * 一天的毫秒数
     */
    private final static int MILLIS_OF_DAY = 24 * 60 * 60 * 1000;

    /**
     * 一天秒数
     */
    public final static int SECONDS_OF_DAY = 24 * 60 * 60;
    /**
     * 7天
     */
    public final static Integer SEVEN_DAYS = 7;

    /**
     * 7天秒数
     */
    public final static int SEVEN_DAYS_SECONDS = 7 * 24 * 60 * 60;



    public static boolean isDateFormat(String dateStr, String format) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        try {
            simpleDateFormat.parse(dateStr);
        } catch (ParseException e) {
            return false;
        }
        return true;
    }

    public static boolean isDateFormat(String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            return false;
        }
        return isDateFormat(dateStr, DATETIME_FORMAT);
    }

    /**
     * 比较d1和d2两个时间的大小
     * 0 : d1 == d2
     * 1: d1>d2
     * -1: d1<d2
     *
     * @param d1
     * @param d2
     * @return
     */
    public static int compare(Date d1, Date d2) {
        if (Objects.isNull(d1) || Objects.isNull(d2)) {
            throw new IllegalArgumentException();
        }
        return d1.compareTo(d2);
    }

    /**
     * 计算今天到指定日期的天数
     * 今天 减去 指定日期 得天数
     *
     * @param date the date
     * @return the Short
     */
    public static Short differOfToday(Date date) {
        return (short) dateDiff(new Date(), date);
    }

    /**
     * 计算日期加天数
     *
     * @param src
     * @param append
     */
    public static Date dateAdd(Date src, int append) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(src);
        cal.add(Calendar.DAY_OF_MONTH, append);
        return cal.getTime();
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
     * @param date
     * @return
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


    public static Date getCurrentDateTime() {
        LocalDateTime localDateTime = LocalDateTime.now();
        ZoneId zoneId = ZoneId.systemDefault();
        Instant instant = localDateTime.atZone(zoneId).toInstant();
        Date date = Date.from(instant);
        return date;
    }

    public static Date getMinDateTime() {
        LocalDate localDate = LocalDate.of(1990, Month.JANUARY, 1);
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zdt = localDate.atStartOfDay(zoneId);
        return Date.from(zdt.toInstant());
    }

    public static LocalDate getLocalDate(Date date) {
        Instant instant = date.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        return instant.atZone(zoneId).toLocalDate();
    }

    public static String convertLocalDateToStr(LocalDate date, String format) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(format);
        return dateTimeFormatter.format(date);
    }

    public static Date convertLocalDateToDate(LocalDate localDate) {
        ZoneId zoneId = ZoneId.systemDefault();
        Instant instant = localDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    public static LocalDate getLocalDate(String date, String formatStr) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(formatStr);
        return LocalDate.parse(date, df);
    }

    public static String convertDateToStr(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_FORMAT);
        return sdf.format(date);
    }

    public static String convertDateToStr(Date date,String pattern) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }




    public static String convertDateToCnStr(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_CN_FORMAT);
        return sdf.format(date);
    }
    public static Date convertStrToDate(String date, String formatStr) {
        SimpleDateFormat sdf = new SimpleDateFormat(formatStr);
        try {
            return sdf.parse(date);
        } catch (ParseException e) {
            throw new RuntimeException(String.format("日期转换异常！%s,%s", date, formatStr));
        }
    }

    public static Date convertStrToDate(String date) {
        if (StringUtils.isBlank(date)) {
            return null;
        }
        return convertStrToDate(date, DATETIME_FORMAT);
    }

    public static ZonedDateTime convertStrToZoneDateTime(String date) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
        return ZonedDateTime.parse(date, dateTimeFormatter);
    }

    public static ZonedDateTime convertStrToZoneDateTime(String date, String format) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(format).withZone(ZoneId.systemDefault());
        return ZonedDateTime.parse(date, dateTimeFormatter);
    }

    /**
     * 获得某天最大时间 yyyy-mm-dd 23:59:59
     * <p>
     * 不设置为最大的值 LocalTime.MAX ，new LocalTime(23, 59, 59, 999_999_999)
     * 因为设置为最大的值后，mysql（有些版本的）会对插入的时间的毫秒值大于500的进位操作，所以在此地设置毫秒值为0.
     *
     * @param date
     * @return
     */
    public static Date getEndOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime endOfDay = localDateTime.with(LocalTime.of(23, 59, 59, 0));
        return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获得某天最小时间 yyyy-mm-dd 00:00:00
     *
     * @param date
     * @return
     */
    public static Date getStartOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        return Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static Date addSecond2Date(int secondAmount, Date date) {
        Date newDate = null;
        if (date != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.SECOND, secondAmount);
            newDate = calendar.getTime();
        }
        return newDate;
    }

    /**
     * 返回给定时间后的按照时间类型重新计算新的时间
     * @param date 时间
     * @param field Calendar.SECOND HOUR 等
     * @param amount 间隔
     * @return 返回给定时间后的按照时间类型重新计算新的时间
     */
    public static Date getTimeByAmount( Date date,int field,int amount) {
        Date newDate = null;
        if (date != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(field, amount);
            newDate = calendar.getTime();
        }
        return newDate;
    }


    /**
     * 几分钟之前
     *
     * @param date
     * @param minutes
     * @return
     */
    public static Date subtractMinutes(Date date, int minutes) {
        Date newDate = null;
        if (date != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.MINUTE, -minutes);
            newDate = calendar.getTime();
        }
        return newDate;
    }

    /**
     * 根据pattern 将字符串转为date (中国时间)
     *
     * @param dateStr
     * @param pattern
     * @return
     * @throws ParseException
     */
    public static Date stringToDate(String dateStr, String pattern) {
        if (StringUtils.isBlank(dateStr) || StringUtils.isEmpty(pattern)) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.CHINA);
            Date date = sdf.parse(dateStr);
            return date;
        } catch (ParseException ex) {
            throw new RuntimeException(String.format("stringToDate日期转换异常:%s", dateStr));
        }
    }

    /**
     * 获取今天日期的前几天或者后几天
     *
     * @param day 整数表示后几天，负数表示前几天
     * @return Date
     */
    public static Date getAssignLastDay(int day) {
        return DateUtils.addDays(new Date(), day);
    }

    /**
     * 一天剩余时间秒数
     * @param currentDate
     * @return
     */
    public static Integer getRemainSecondsOneDay(Date currentDate) {
        LocalDateTime midnight = LocalDateTime.ofInstant(currentDate.toInstant(),
                ZoneId.systemDefault()).plusDays(1).withHour(0).withMinute(0)
                .withSecond(0).withNano(0);
        LocalDateTime currentDateTime = LocalDateTime.ofInstant(currentDate.toInstant(),
                ZoneId.systemDefault());
        long seconds = ChronoUnit.SECONDS.between(currentDateTime, midnight);
        return (int) seconds;
    }

    /**
     * 获取昨天0点时间和今天0点时间
     * @return
     */
    public static Map<String, Date> zeroTimeYesAndToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        Date zero = cal.getTime();
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)-1, 0, 0, 0);
        Date yzero  = cal.getTime();
        Map<String, Date> map = new HashMap<>();
        map.put("today", zero);
        map.put("yesterday", yzero);
        return map;
    }
}
