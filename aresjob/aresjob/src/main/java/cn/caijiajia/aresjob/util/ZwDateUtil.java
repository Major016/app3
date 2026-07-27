package cn.caijiajia.aresjob.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.util.*;

/**
 * @Author: PeiShouWen
 * @Description: 日期工具类
 * @Date 10:28 2017/3/13
 */
public class ZwDateUtil {

    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * 获取当前日期 Date 类型
     *
     * @return
     */
    public static Date getPlusDate(long value) {
        LocalDate nowLocalDate = getNowLocalDate().plusDays(value);
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = nowLocalDate.atStartOfDay().atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取当前日期
     *
     * @return
     */
    public static LocalDate getNowLocalDate() {
        return LocalDate.now();
    }

    /**
     * 获取当前时间
     *
     * @return
     */
    public static LocalDateTime getNowLocalDateTime() {
        return LocalDateTime.now();
    }

    /**
     * 获取指定的日期
     *
     * @param year
     * @param month
     * @param dayOfMonth
     * @return
     */
    public static LocalDate getDefinedLocalDate(int year, int month, int dayOfMonth) {
        return LocalDate.of(year, month, dayOfMonth);
    }

    /**
     * 获取当前日期 Date 类型
     *
     * @return
     */
    public static Date getNowDate() {
        LocalDate nowLocalDate = getNowLocalDate();
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = nowLocalDate.atStartOfDay().atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取当前时间 Date类型
     *
     * @return
     */
    public static Date getNowDateTime() {
        LocalDateTime nowLocalDateTime = getNowLocalDateTime();
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = nowLocalDateTime.atZone(zone).toInstant();
        return Date.from(instant);
    }



    /**
     * 获取当前日期和时间
     *
     * @return
     */
    public static String getDateTime() {
        return fomratterDate(new Date(), DATE_TIME_PATTERN);
    }

    /**
     * 获取当前日期
     *
     * @return
     */
    public static String getDate() {
        return fomratterDate(new Date(), "yyyy-MM-dd");
    }

    public static String fomratterDate(Date date, String format) {
        if (date == null){
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(format == null ? DATE_TIME_PATTERN : format);
        return sdf.format(date);
    }


    /**
     * 转换日期 20080101 -> Date
     *
     * @param dateStr 日期字符串
     * @param format  日期的字符串格式如yyyyMMdd
     * @return Date 日期
     * @throws ParseException 日期解析异常
     */
    public static Date getUtilDate(String dateStr, String format) throws ParseException {
        if (dateStr == null || dateStr.length() == 0){
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(format == null ? DATE_TIME_PATTERN : format);
        return sdf.parse(dateStr);
    }

    /**
     * 转换日期 20080101 -> Date
     *
     * @param dateStr 日期字符串
     * @return Date 日期
     * @throws ParseException 日期解析异常
     */
    public static Date getFormatDate(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.length() == 0){
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.parse(dateStr);
    }

    /**
     * 转换日期 20080101111111 -> DateTime
     *
     * @param dateStr 日期字符串
     * @return Date 日期
     * @throws ParseException 日期解析异常
     */
    public static Date getFormatDateTime(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.length() == 0){
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_TIME_PATTERN);
        return sdf.parse(dateStr);
    }

    /**
     * 获取一天的开始时间
     *
     * @return
     */
    public static LocalDateTime getDayStart(LocalDateTime time) {
        return time.withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
    }
    public static LocalDateTime getDayEnd(LocalDateTime time) {
        return time.withHour(23)
                .withMinute(59)
                .withSecond(59);
    }

    /**
     * 获取指定日期的毫秒
     *
     * @return
     */
    public static Long getMilliByTime(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * LocalDate转Date后返回时间戳
     *
     * @param localDate
     * @return
     */
    public static Long getDateTimesamp(LocalDate localDate) {
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zdt = localDate.atStartOfDay(zoneId);
        Date date = Date.from(zdt.toInstant());
        return date.getTime();
    }

    /**
     * 获取当前日期的下一天 日期
     *
     * @param date
     * @return
     */
    public static Date getNextDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTime();
    }

    /**
     * @return java.util.Date
     * @Author fan.cheng
     * 功能描述: localDate转Date
     * 方法名:<localDateToDate>
     * @Date 2019/10/30 15:16
     * @Param [localDate]
     **/
    public static Date localDateToDate(LocalDate localDate) {
        ZoneId zone = ZoneId.systemDefault();
        Instant instant = localDate.atStartOfDay().atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * @return java.util.Date
     * @Author fan.cheng
     * 功能描述: 当前日期增加N天
     * 方法名:<plusDays>
     * @Date 2019/12/3 17:00
     * @Param [outEndCycle]
     **/
    public static Date plusDays(int add) {
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        //+1今天的时间加一天
        calendar.add(Calendar.DAY_OF_MONTH, +add);
        date = calendar.getTime();
        return date;
    }

    /**
     * 获取当月开始时间戳
     *
     * @param dateTimeMillis 当前时间戳
     * @Author chenchen.zhang
     * @return
     */
    public static Long getMonthStartTime(Long dateTimeMillis) {
        Calendar c = Calendar.getInstance();
        c.setTime(new Date(dateTimeMillis));

        //设置为1号,当前日期既为本月第一天
        c.set(Calendar.DAY_OF_MONTH, 1);
        //将小时至0
        c.set(Calendar.HOUR_OF_DAY, 0);
        //将分钟至0
        c.set(Calendar.MINUTE, 0);
        //将秒至0
        c.set(Calendar.SECOND,0);
        //将毫秒至0
        c.set(Calendar.MILLISECOND, 0);
        // 获取本月第一天的时间戳
        return c.getTimeInMillis();
    }
    /**
     * 获取当月的结束时间戳
     *
     * @param dateTimeMillis 当前时间戳
     * @Author chenchen.zhang
     * @return
     */
    public static Long getMonthEndTime(Long dateTimeMillis) {
        Calendar c = Calendar.getInstance();
        c.setTime(new Date(dateTimeMillis));

        //设置为当月最后一天
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        //将小时至23
        c.set(Calendar.HOUR_OF_DAY, 23);
        //将分钟至59
        c.set(Calendar.MINUTE, 59);
        //将秒至59
        c.set(Calendar.SECOND,59);
        //将毫秒至999
        c.set(Calendar.MILLISECOND, 999);
        // 获取本月最后一天的时间戳
        return c.getTimeInMillis();
    }

    /**
     * @return java.util.Date
     * @Author fan.cheng
     * 功能描述: 某个日期减少多少天数的日期
     * 方法名:<plusDays>
     * @Date 2019/12/3 17:00
     * @Param [outEndCycle]
     **/
    public static Date lowerDays(Date date,int lower) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        //在传入的日期上减去某个天数
        calendar.add(Calendar.DATE, -lower);
        date = calendar.getTime();
        return date;
    }

    /**
     * @return java.util.Date
     * @Author fan.cheng
     * 功能描述: 某个日期前一个月的日期
     * 方法名:<plusDays>
     * @Date 2019/12/3 17:00
     * @Param [outEndCycle]
     **/
    public static List<Date> lowerMonth(Date date) {
        List<Date> dateList = new ArrayList<>();
        for(int i =0;i<7;i++){
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DATE, +i);
            //在传入的月份上获取前一个
            calendar.add(Calendar.MONTH, -1);
            Date dateOne= calendar.getTime();
            dateList.add(dateOne);
        }
        return dateList;
    }
    // 获得某天最大时间
    public static Date getEndOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);
        return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获得某天最大时间 yyyy-MM-dd HH:mm:ss
      */
    public static Date getEndOfDay1(Date date) throws Exception{
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);
        Date from = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
        String s = ZwDateUtil.fomratterDate(from, null);
        return ZwDateUtil.getFormatDateTime(s);
    }

    /**
     * 获得某天最小时间
      */
    public static Date getStartOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        return Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static int getDay(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return localDate.getDayOfMonth();
    }

    public static int getMonth(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return localDate.getMonthValue();
    }

    public static int getYear(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return localDate.getYear();
    }

    public static Integer getAge(Date birthDay) {
        if (Objects.isNull(birthDay)) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        if (cal.before(birthDay)) { //出生日期晚于当前时间，无法计算
            throw new IllegalArgumentException(
                    "The birthDay is before Now.It's unbelievable!");
        }
        //当前年份
        int yearNow = cal.get(Calendar.YEAR);
        //当前月份
        int monthNow = cal.get(Calendar.MONTH);
        //当前日期
        int dayOfMonthNow = cal.get(Calendar.DAY_OF_MONTH);
        cal.setTime(birthDay);
        int yearBirth = cal.get(Calendar.YEAR);
        int monthBirth = cal.get(Calendar.MONTH);
        int dayOfMonthBirth = cal.get(Calendar.DAY_OF_MONTH);
        //计算整岁数
        int age = yearNow - yearBirth;
        if (monthNow <= monthBirth) {
            if (monthNow == monthBirth) {
                if (dayOfMonthNow < dayOfMonthBirth) {
                    //当前日期在生日之前，年龄减一
                    age--;
                }
            }else{
                //当前月份在生日之前，年龄减一
                age--;
            }
        }
        return age;
    }

    public static Date dealDateFormat(String dateTime) throws ParseException {
        SimpleDateFormat defaultFormat = new SimpleDateFormat(DATE_TIME_PATTERN);
        if(dateTime.matches("^[0-9]*$")) {
            return defaultFormat.parse(defaultFormat.format(Long.valueOf(dateTime)));
        }
        dateTime = dateTime.replace("Z", " UTC");
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS Z");
        Date time = format.parse(dateTime);
        return defaultFormat.parse(defaultFormat.format(time));
    }

}
