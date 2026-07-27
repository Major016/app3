package cn.caijiajia.aresjob.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;

public class LocalDateUtils {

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

    public static int getCurrentYear() {
        LocalDate localDate = LocalDate.now();
        return localDate.getYear();
    }

    public static int getCurrentMonth() {
        LocalDate localDate = LocalDate.now();
        return localDate.getMonthValue();
    }

    public static String getDateStr() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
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
}
