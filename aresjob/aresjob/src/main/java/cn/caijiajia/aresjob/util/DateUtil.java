package cn.caijiajia.aresjob.util;

import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.ResolverStyle;
import java.util.*;

public class DateUtil {

    private final static Logger log = LoggerFactory.getLogger(DateUtil.class);

    public static final String YM = "yyyyMM";
    public static final String YMD = "yyyyMMdd";
    public static final String YMD2 = "yyyy-MM-dd";
    public static final String YMD3 = "yyyy/MM/dd";
    public static final String YMDHMS = "yyyyMMddHHmmss";
    public static final String YMDHMS2 = "yyyy-MM-dd HH:mm:ss";

    public static final String YMDHMS3 = "yyyy/MM/dd HH:mm:ss";

    public static final String YMDHM = "yyyy-MM-dd HH:mm";

    public static final String YMD000 = "yyyy-MM-dd 00:00:00";

    public static final DateTimeFormatter YMD_FORMATTER = DateTimeFormat.forPattern(YMD);
    public static final DateTimeFormatter YMD_FORMATTER2 = DateTimeFormat.forPattern(YMD2);
    public static final DateTimeFormatter YMD_FORMATTER3 = DateTimeFormat.forPattern(YMD3);
    public static final DateTimeFormatter YMDHMSS_FORMATTER = DateTimeFormat.forPattern(YMDHMS);
    public static final DateTimeFormatter YMDHMSS_FORMATTER2 = DateTimeFormat.forPattern(YMDHMS2);

    public static final String UUUUMMDD = "uuuuMMdd";

    /**
     * The constant UUUUMMDD_FORMATTER_STRICT.
     */
    public static final java.time.format.DateTimeFormatter UUUUMMDD_FORMATTER_STRICT = java.time.format.DateTimeFormatter.ofPattern(UUUUMMDD).withResolverStyle(ResolverStyle.STRICT);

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

    public static Date convert2Date(String dateStr, String formatterStr) throws ParseException {
        Preconditions.checkNotNull(dateStr);
        SimpleDateFormat formatter = new SimpleDateFormat(formatterStr);
        return formatter.parse(dateStr);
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
        return (c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR))
                && (c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH))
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

        SimpleDateFormat format = new SimpleDateFormat(YMD2);

        String maxDateStr = format.format(maxDate);
        String minDateStr = format.format(minDate);

        // 根据相差的毫秒数计算
        try {
            return (int) ((format.parse(maxDateStr).getTime()
                    - format.parse(minDateStr).getTime())
                    / (24 * 3600 * 1000));
        } catch (ParseException e) {
//            throw new CjjServerException(e);
        }
        return 0;
    }

    /**
     * 获取指定时间n个小时整点时间
     *
     * @param date
     * @return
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


    public static Date localDateTime2date(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 根据输入日期找出查询的时间范围
     *
     * @param externalDataStr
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
        return calendar.get(Calendar.YEAR) + "年"
                + (calendar.get(Calendar.MONTH) + 1) + "月"
                + calendar.get(Calendar.DATE) + "日";
    }

    public static Date currentDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static Date getMonthStart(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int index = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.add(Calendar.DATE, (1 - index));
        return calendar.getTime();
    }

    public static Date getMonthEnd(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, 1);
        int index = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.add(Calendar.DATE, (-index));
        return calendar.getTime();
    }

    public static Date getNext(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, 1);
        return calendar.getTime();
    }

    public static Date getYesterDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, -1);
        return calendar.getTime();
    }

    public static int getDaysByYearMonth(int year, int month) {
        Calendar a = Calendar.getInstance();
        a.set(Calendar.YEAR, year);
        a.set(Calendar.MONTH, month - 1);
        a.set(Calendar.DATE, 1);
        a.roll(Calendar.DATE, -1);
        return a.get(Calendar.DATE);
    }

    public static Date addDays(Date date, int days) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(date);
        gregorianCalendar.add(Calendar.DATE, days);
        return gregorianCalendar.getTime();
    }

    public static Date addHours(Date date, int hour) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(date);
        gregorianCalendar.add(Calendar.HOUR_OF_DAY, hour);
        return gregorianCalendar.getTime();
    }

    /**
     * 添加分钟
     *
     * @param date date
     * @param min min
     * @return Date
     */
    public static Date addMins(Date date, int min) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(date);
        gregorianCalendar.add(Calendar.MINUTE, min);
        return gregorianCalendar.getTime();
    }

    public static Date subtractDays(Date date, int days) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(date);
        gregorianCalendar.add(Calendar.DATE, -days);
        return gregorianCalendar.getTime();
    }


    /**
     * 计算两日期差
     *
     * @throws ParseException
     */
    public static int daysBetween(Date smdate, Date bdate){
        if(Objects.isNull(smdate) || Objects.isNull(bdate)){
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
            log.error("日期解析异常,e={}",e);
            return 0;
        }
    }

    /**
     *
     * 描述:获取下一个月的第一天.
     *
     * @return
     */
    public static Date getNextFirstDayOfMonth() {
        SimpleDateFormat dft = new SimpleDateFormat("yyyyMMdd");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMinimum(Calendar.DAY_OF_MONTH));
        return calendar.getTime();
    }

    /**
     * 获取今天
     */
    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    /**
     * 判断时间是否在指定时间段内
     */
    public static Boolean isBetween(Date beginTime,Date endTime,Date now){
        if(Objects.isNull(beginTime) || Objects.isNull(endTime) || Objects.isNull(now)){
            return false;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");

        String s1 = sdf.format(beginTime);
        String s2 = sdf.format(endTime);
        String s3 = sdf.format(now);
        int s11 = Integer.valueOf(s1.split(":")[0])*3600+Integer.valueOf(s1.split(":")[1])*60+Integer.valueOf(s1.split(":")[2]);
        int s21 = Integer.valueOf(s2.split(":")[0])*3600+Integer.valueOf(s2.split(":")[1])*60+Integer.valueOf(s2.split(":")[2]);
        int s31 = Integer.valueOf(s3.split(":")[0])*3600+Integer.valueOf(s3.split(":")[1])*60+Integer.valueOf(s3.split(":")[2]);
        if(s31>s11&& s31<s21){
            return true;
        }
        return false;
    }

    public static int getMonthFromDate(Date date){
        Calendar calendar = Calendar.getInstance();
        if(Objects.nonNull(date)){
            calendar.setTime(date);
        }
        return   calendar.get(Calendar.MONTH);
    }
    public static int getYearFromDate(Date date){
        Calendar calendar = Calendar.getInstance();
        if(Objects.nonNull(date)){
            calendar.setTime(date);
        }
        return   calendar.get(Calendar.YEAR);
    }

    /**
     * 获取下一个月份最后一天
     *
     */
    public static String getMaxMonthDate() {
        SimpleDateFormat dft = new SimpleDateFormat(YMD2);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

        return dft.format(calendar.getTime());
    }
}
