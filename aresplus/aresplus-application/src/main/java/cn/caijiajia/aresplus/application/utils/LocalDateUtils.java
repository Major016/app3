package cn.caijiajia.aresplus.application.utils;


import cn.caijiajia.aresplus.dto.common.Constants;
import org.apache.commons.lang3.StringUtils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.Date;

/**
 * 时间日期工具类
 * <p>
 * 提供基于 Java 8 时间 API 的日期时间处理工具方法,包括:
 * <ul>
 *   <li>日期加减运算(天/月)</li>
 *   <li>日期格式转换(Date 与 LocalDate 互转)</li>
 *   <li>时间边界获取(当天开始/结束时间)</li>
 *   <li>日期判断(是否为月初、是否为指定运行日期)</li>
 *   <li>时间格式化与秒数转换</li>
 * </ul>
 *
 * @author system
 * @since 2020/11/30
 */
public class LocalDateUtils {

    /**
     * 获取相隔指定天数之后(或之前)的日期
     * <p>
     * 该方法会将原始日期转换为 LocalDate,进行天数加减运算后,
     * 再转换回 Date 类型。返回的时间为目标日期的 00:00:00
     *
     * @param originalDate 原始日期
     * @param value        天数偏移量,正数表示未来,负数表示过去
     * @return 计算后的日期(时间部分为 00:00:00)
     */
    public static Date getAfterSeveralDaysDate(Date originalDate, int value) {
        // 获取系统默认时区
        ZoneId zoneId = ZoneId.systemDefault();
        // 将 Date 转换为 LocalDate
        LocalDate originalLocalDate = originalDate.toInstant().atZone(zoneId).toLocalDate();
        // 加减天数
        originalLocalDate = originalLocalDate.plusDays(value);
        // 转换回 Date,时间为当天 00:00:00
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取相隔指定月数之后(或之前)的日期
     * <p>
     * 保持日期部分不变,仅调整月份。例如:2023-01-15 加 2 个月 = 2023-03-15
     * 如果目标月份没有对应的日期(如1月31日加1月),会自动调整为该月最后一天
     *
     * @param originalDate 原始日期
     * @param value        月数偏移量,正数表示未来,负数表示过去
     * @return 计算后的日期(时间部分为 00:00:00)
     */
    public static Date getAfterSeveralMonthDate(Date originalDate, int value) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = originalDate.toInstant().atZone(zoneId).toLocalDate();
        // 月份加减
        originalLocalDate = originalLocalDate.plusMonths(value);
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取相隔指定月数之后(或之前)该月的最后一天
     * <p>
     * 先进行月份加减,然后将日期调整为该月的最后一天。
     * 例如:2023-01-15 加 2 个月 = 2023-03-31
     *
     * @param originalDate 原始日期
     * @param value        月数偏移量,正数表示未来,负数表示过去
     * @return 目标月份最后一天的日期(时间部分为 00:00:00)
     */
    public static Date getAfterSeveralMonthLastDate(Date originalDate, int value) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = originalDate.toInstant().atZone(zoneId).toLocalDate();
        // 月份加减
        originalLocalDate = originalLocalDate.plusMonths(value);
        // 调整到该月最后一天
        originalLocalDate = originalLocalDate.with(TemporalAdjusters.lastDayOfMonth());
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }


    /**
     * 获取指定日期当天的结束时间(23:59:59.999999999)
     * <p>
     * 使用 LocalTime.MAX 获取一天的最大时间值
     *
     * @param date 指定日期
     * @return 当天的结束时间(23:59:59.999999999)
     */
    public static Date getEndOfDay(Date date) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        // 使用 LocalTime.MAX 设置为当天最后一刻
        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);
        return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取指定日期当天的结束时间(23:59:59.000)
     * <p>
     * 使用 Calendar 设置时分秒,毫秒设为 0
     *
     * @param date 指定日期
     * @return 当天的结束时间(23:59:59.000)
     */
    public static Date getEndTime(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        // 设置为当天 23:59:59
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 0);
        return  calendar.getTime();
    }

    /**
     * 判断指定日期是否为配置的可运行日期
     * <p>
     * 用于定时任务调度,检查当前日期是否在配置的运行日期列表中。
     * dateStr 格式为逗号分隔的月内日期,如 "1,15,30" 表示每月1号、15号、30号
     *
     * @param now     当前日期
     * @param dateStr 运行日期配置字符串,格式为 "1,15,30"
     * @return true-是可运行日期, false-不是可运行日期
     */
    public static boolean isRunDate(Date now, String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            return false;
        }
        // 按逗号分割日期配置
        String[] splitDays = dateStr.split(",");
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate nowDate = now.toInstant().atZone(zoneId).toLocalDate();
        for (String strday : splitDays) {
            if (StringUtils.isBlank(strday)) {
                continue;
            }
            LocalDate nowLocalDate = LocalDate.now();
            // 计算本月指定日期(从月初开始加天数)
            LocalDate localDate = nowLocalDate.with(TemporalAdjusters.firstDayOfMonth()).plusDays(Integer.valueOf(strday) - 1L);
            if (nowDate.compareTo(localDate) == 0) {
                return true;
            }
        }
        return false;
    }


    /**
     * 获取当前月份
     *
     * @return 当前月份值(1-12)
     */
    public static int getCurrentMonth() {
        LocalDate localDate = LocalDate.now();
        return localDate.getMonthValue();
    }

    /**
     * 获取当前年份
     *
     * @return 当前年份值,如 2023
     */
    public static int getCurrentYear() {
        LocalDate localDate = LocalDate.now();
        return localDate.getYear();
    }

    /**
     * 获取当前日期时间的格式化字符串
     * <p>
     * 使用 Constants.DATE_TIME_PATTERN 定义的格式进行格式化
     *
     * @return 格式化后的日期时间字符串
     */
    public static String getDateStr() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern(Constants.DATE_TIME_PATTERN));
    }

    /**
     * 获取指定年份某月某日的日期
     * <p>
     * 基于给定的日期,取其年份,然后定位到该年的指定月份和日期。
     * 例如:date=2023-06-15, month=3, days=10, 返回 2023-03-10
     *
     * @param date  基准日期(用于确定年份)
     * @param month 目标月份(1-12)
     * @param days  目标日期(1-31)
     * @return 指定年月日的日期(时间部分为 00:00:00)
     */
    public static Date getSomeMonthSomeDay(Date date, int month, int days) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate originalLocalDate = date.toInstant().atZone(zoneId).toLocalDate();
        // 先调整到该年第一天
        originalLocalDate = originalLocalDate.with(TemporalAdjusters.firstDayOfYear());
        // 加上月份偏移(month-1是因为1月为第1个月)
        originalLocalDate = originalLocalDate.plusMonths(month - 1L);
        // 加上日期偏移(days-1是因为1号为第1天)
        originalLocalDate = originalLocalDate.plusDays(days - 1L);
        Instant instant = originalLocalDate.atStartOfDay().atZone(zoneId).toInstant();
        return Date.from(instant);
    }

    /**
     * 判断指定日期是否为当月第一天
     *
     * @param date 待判断的日期
     * @return true-是月初(1号), false-不是月初
     */
    public static boolean isFirstDayOfMonth(Date date) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate nowDate = date.toInstant().atZone(zoneId).toLocalDate();
        int dayOfMonth = nowDate.getDayOfMonth();
        return dayOfMonth == 1;
    }

    /**
     * 计算当前时间距离明天零点的毫秒数
     * <p>
     * 用于缓存过期时间设置,确保缓存在每天零点自动失效
     *
     * @return 距离明天零点的毫秒数
     */
    public static long nowToTomorrowSeconds() {
        // 计算从现在到今天 23:59:59.999999999 的时间差
        return Duration.between(LocalDateTime.now(), LocalDateTime.of(LocalDate.now(), LocalTime.MAX)).toMillis();
    }

    /**
     * 将秒数转换为时分秒格式的字符串
     * <p>
     * 将总秒数转换为 HH:mm:ss 格式的时间字符串。
     * 例如:541秒 = 9分1秒 = 00:09:01
     *
     * @param time 秒数(字符串格式)
     * @return HH:mm:ss 格式的时间字符串
     */
    public static String getTime(String time) {
        double s = Double.parseDouble(time);
        // 计算小时数
        Integer h = (int) (s / (60 * 60));
        // 计算分钟数
        Integer min = (int) (s / 60 - h * 60);
        // 计算秒数
        Integer seconds = (int) (s - min * 60 - h * 60 * 60);

        // 格式化分钟(补零)
        String m = null;
        String ss = null;
        if (min > 10) {
            m = String.valueOf(min);
        } else {
            m = "0" + min;
        }
        // 格式化秒(补零)
        if (seconds > 10) {
            ss = String.valueOf(seconds);
        } else {
            ss = "0" + seconds;
        }
        // 组装时间字符串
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
     * 将 LocalDate 转换为 Date 类型
     * <p>
     * 转换后的 Date 时间部分为 00:00:00,使用系统默认时区
     *
     * @param localDate LocalDate 对象
     * @return Date 对象,如果 localDate 为 null 则返回 null
     */
    public static Date toDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        ZoneId zone = ZoneId.systemDefault();
        // 将 LocalDate 转为当天零点的 Instant,再转为 Date
        Instant instant = localDate.atStartOfDay().atZone(zone).toInstant();
        return Date.from(instant);
    }

    /**
     * 将 Date 转换为 LocalDate 类型
     * <p>
     * 只保留日期部分,丢弃时间部分,使用系统默认时区
     *
     * @param date Date 对象
     * @return LocalDate 对象,如果 date 为 null 则返回 null
     */
    public static LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        ZoneId zone = ZoneId.systemDefault();
        // 将 Date 转为 Instant,再转为 LocalDate
        return date.toInstant().atZone(zone).toLocalDate();
    }
}
