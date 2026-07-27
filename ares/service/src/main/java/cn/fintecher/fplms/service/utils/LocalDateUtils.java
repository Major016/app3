package cn.fintecher.fplms.service.utils;

import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.StringToLong;
import org.apache.commons.lang3.StringUtils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

/**
 * @Description 时间日期计算
 * @Date 2020/11/30 13:57
 **/

public class LocalDateUtils {

    /**
     * @Description 获取相隔几天之后的日期
     * @Date 2020/11/30 13:59
     **/
    public static Date getAfterSeveralDaysDate(Date originalDate, int value) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = originalDate.toInstant().atZone(zoneId).toLocalDate();
        originalLocalDate = originalLocalDate.plusDays(value);
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * @Description 获取相隔几个月
     * @Date 2020/11/30 13:59
     **/
    public static Date getAfterSeveralMonthDate(Date originalDate, int value) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = originalDate.toInstant().atZone(zoneId).toLocalDate();
        originalLocalDate = originalLocalDate.plusMonths(value);
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * @Description 获取相隔几个月一起最后一天的日期
     * @Date 2020/11/30 13:59
     **/
    public static Date getAfterSeveralMonthLastDate(Date originalDate, int value) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = originalDate.toInstant().atZone(zoneId).toLocalDate();
        originalLocalDate = originalLocalDate.plusMonths(value);
        originalLocalDate = originalLocalDate.with(TemporalAdjusters.lastDayOfMonth());
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }


    /**
     * @Description 某天23:59:59
     * @Date 2020/11/30 13:59
     **/
    public static Date getEndOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);
        return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }
    public static Date getEndTime(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 0);
        return  calendar.getTime();
    }

    /**
     * @Description 查看是否是可运行时间
     * @Date 2020/11/30 17:36
     **/
    public static boolean isRunDate(Date now, String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            return false;
        }
        String[] splitDays = dateStr.split(",");
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate nowDate = now.toInstant().atZone(zoneId).toLocalDate();
        for (String strday : splitDays) {
            if (StringUtils.isBlank(strday)) {
                continue;
            }
            LocalDate nowLocalDate = LocalDate.now();
            LocalDate localDate = nowLocalDate.with(TemporalAdjusters.firstDayOfMonth()).plusDays(Integer.valueOf(strday) - 1L);
            if (nowDate.compareTo(localDate) == 0) {
                return true;
            }
        }
        return false;
    }


    public static int getCurrentMonth() {
        LocalDate localDate = LocalDate.now();
        return localDate.getMonthValue();
    }

    public static int getCurrentYear() {
        LocalDate localDate = LocalDate.now();
        return localDate.getYear();
    }

    public static String getDateStr() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern(Constants.DATE_TIME_PATTERN));
    }

    /**
     * @Description 第几个月第几日
     * LocalDate originalLocalDate = new Date().toInstant().atZone(zoneId).toLocalDate();
     * @Date 2020/11/30 13:59
     **/
    public static Date getSomeMonthSomeDay(Date date, int month, int days) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = date.toInstant().atZone(zoneId).toLocalDate();
        originalLocalDate = originalLocalDate.with(TemporalAdjusters.firstDayOfYear());
        originalLocalDate = originalLocalDate.plusMonths(month - 1L);
        originalLocalDate = originalLocalDate.plusDays(days - 1L);
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * @Description 是否每月第一天
     * @Date 2020/11/30 13:59
     **/
    public static boolean isFirstDayOfMonth(Date date) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate nowDate = date.toInstant().atZone(zoneId).toLocalDate();
        int dayOfMonth = nowDate.getDayOfMonth();
        return dayOfMonth == 1;
    }

    /**
     * 当前距离明天还有多少毫秒
     */
    public static long nowToTomorrowSeconds() {
        return Duration.between(LocalDateTime.now(), LocalDateTime.of(LocalDate.now(), LocalTime.MAX)).toMillis();
    }

    public static Long getUniqueId() {
        return StringToLong.covertStringToLong(UUID.randomUUID().toString());
    }

    /**
     * 将秒数转换为基于00:00:00的时间
     * 如541=9*60+1，表示09:01
     *
     * @return
     */
    public static String getTime(String time) {
        double s = Double.parseDouble(time);
        Integer h = (int) (s / (60 * 60));

        Integer min = (int) (s / 60 - h * 60);

        Integer seconds = (int) (s - min * 60 - h * 60 * 60);

        String m = null;
        String ss = null;
        if (min > 10) {
            m = String.valueOf(min);
        } else {
            m = "0" + min;
        }
        if (seconds > 10) {
            ss = String.valueOf(seconds);
        } else {
            ss = "0" + seconds;
        }
        if (Integer.parseInt(time) / 60 > 0) {

            if (h < 10) {
                time = "0" + h + ":" + m + ":" + ss;
            } else {
                time = h + ":" + m + ":" + ss;
            }
        } else {
            time = "00:" + m + ":" + ss;
        }
        return time;
    }

}
