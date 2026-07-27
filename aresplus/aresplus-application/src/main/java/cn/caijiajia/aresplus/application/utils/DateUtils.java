package cn.caijiajia.aresplus.application.utils;

import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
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
 * 时间管理工具
 *
 * @author wudi
 */
@Slf4j
public class DateUtils {
    public static final String YMD = "yyyyMMdd";
    public static final String YMD2 = "yyyy-MM-dd";
    public static final String YMD3 = "yyyy/MM/dd";
    public static final String YMDHMS = "yyyyMMddHHmmss";
    public static final String YMDHMS2 = "yyyy-MM-dd HH:mm:ss";
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String YM = "yyyyMM";
    public static final String YMD01 = "yyyy-MM-01";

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
     * @return String
     */
    public static String format(Date date) {
        return format(date, YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 转化时间
     *
     * @param date    date
     * @param pattern pattern
     * @return String
     */
    public static String format(Date date, String pattern) {
        return DateTimeFormatter.
                ofPattern(pattern)
                .format(LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()));
    }


    public static String convert2Str(Date date) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(YMDHMS);
        return formatter.format(date);
    }

    public static String convert2Str(Date date, String formatterStr) {
        Preconditions.checkNotNull(date);
        SimpleDateFormat formatter = new SimpleDateFormat(formatterStr);
        return formatter.format(date);
    }

    /**
     * 获取下一个月份最后一天
     *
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
     */
    public static String getCurrentMonthMaxDate() {
        SimpleDateFormat dft = new SimpleDateFormat(YMD2);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

        return dft.format(calendar.getTime());
    }

    /**
     * 获取指定日期所在月份的最后一天
     *
     * @param date 指定日期
     * @return 该日期所在月份的最后一天的字符串表示（格式为 yyyy-MM-dd）
     */
    public static Date getLastDayOfMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        return calendar.getTime();
    }

    /**
     * 获取天
     *
     * @param date 日期
     * @return int
     */
    public static int getDayOfMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.DAY_OF_MONTH);
    }

    /**
     *
     * @param smdate
     * @param bdate
     * @return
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
            log.warn("smdate:{},bdate:{},日期解析异常,e={}",smdate,bdate,e);
            return 0;
        }
    }

    /**
    * 获取一天的结束时间
    */
    public static Date getTimeAtEndOfDay(Date date) {
        return new DateTime(date).withHourOfDay(23).withMinuteOfHour(59).withSecondOfMinute(59).withMillisOfSecond(0).toDate();
    }
    /**
     * 获取一天的开始时间
     */
    public static Date getTimeAtStartOfDay(Date date) {
        return new DateTime(date).withTimeAtStartOfDay().toDate();
    }

    public static Date convert2Date(String dateStr, String formatterStr) {
        SimpleDateFormat formatter = new SimpleDateFormat(formatterStr);
        Date date = null;
        try {
           date =  formatter.parse(dateStr);
        }catch (Exception e){
            log.warn("dateStr:{},formatterStr:{},时间格式错误",dateStr,formatterStr);
        }
        return date;
    }

    public static Date addDays(Date date, int days) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(date);
        gregorianCalendar.add(Calendar.DATE, days);
        return gregorianCalendar.getTime();
    }

    public static Date addMonths(Date date, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, month);
        return calendar.getTime();
    }

    /**
     * 获取当前日期
     *
     * @return
     */
    public static String getCurrentDate() {
        return convert2Str(new Date(), YMD2);
    }

    /**
     * 获取当前日期 Date 类型
     *
     * @return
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
     * @return
     */
    public static LocalDateTime getNowLocalDateTime() {
        return LocalDateTime.now();
    }


    public static String getDateByYmd(String date){
        if(StringUtils.isBlank(date)){
            return null;
        }
        return date.replace("年","-").replace("月","-").replace("日","");
    }

    public static Date currentDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }

    // 只做天的差
    public static int daysBt(Date maxDate, Date minDate) {
        SimpleDateFormat format = new SimpleDateFormat(DateUtils.YMD2);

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
     * 计算两个日期之间的秒数
     *
     * @param maxDate 最大日期
     * @param minDate 最小日期
     * @return long
     */
    public static long minutesBt(Long maxDate, Long minDate) {
        if (maxDate == null || minDate == null) {
            return -1;
        }
        // 计算时间差（毫秒）
        long timeDifferenceInMillis = maxDate - minDate;
        // 将时间差转换为秒
        return timeDifferenceInMillis / 1000;
    }
}
