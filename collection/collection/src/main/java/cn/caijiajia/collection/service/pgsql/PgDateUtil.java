package cn.caijiajia.collection.service.pgsql;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PgDateUtil {
    private static final Logger logger = LoggerFactory.getLogger(PgDateUtil.class);
    public static SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    public static SimpleDateFormat tFormat1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
    public static SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd");
    static SimpleDateFormat format3 = new SimpleDateFormat("yyyy年M月d日");

    /**
     * 获取日期字符 yyyy-MM-dd
     *
     * @param date
     * @return
     */
    public static final String getDateStr(Date date) {
        String result = "";
        if (date != null) {
            result = dayFormat.format(date);
        }
        return result;
    }

    /**
     * 根据字符串获取时间
     *
     * @param dateStr
     * @return
     */
    public static Date getDateByStr(String dateStr, String formatStr) {
        SimpleDateFormat formt = new SimpleDateFormat(formatStr);
        Date date = null;
        try {
            if (StringUtils.isNotEmpty(dateStr)) {
                date = formt.parse(dateStr);
            }
        } catch (ParseException e) {
        }
        return date;
    }

    /**
     * 获取日期和时间字符 yyyy-MM-dd HH:mm:ss
     *
     * @param date
     * @return
     */
    public static final String getDateTimeStr(Date date) {
        String result = "";
        if (date != null) {
            result = format1.format(date);
        }
        return result;
    }

    /**
     * 按照特定格式获取日期字符
     *
     * @param date
     * @param formatStr
     * @return
     */
    public static final String getDateByFormat(Date date, String formatStr) {
        SimpleDateFormat f1 = new SimpleDateFormat(formatStr);
        String result = "";
        if (date != null) {
            result = f1.format(date);
        }
        return result;
    }


    /**
     * 获取哪周周几的日期
     *
     * @param n
     * @param week
     * @return
     */
    public static Date getDayOfWeek(int n, int week, String timeStr) {

        Calendar cal = Calendar.getInstance();
        // n为推迟的周数，1本周，-1向前推迟一周，2下周，依次类推
        // int n = -1;
        String monday;
        cal.add(Calendar.DATE, n * 7);
        // 想周几，这里就传几Calendar.MONDAY（TUESDAY...）
        cal.set(Calendar.DAY_OF_WEEK, week);
        monday = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
        Date parse = null;
        try {
            parse = format1.parse(monday + " " + timeStr);
        } catch (ParseException e) {
            //logger.error(e.getMessage(), e);
        }
        return parse;
    }

    /**
     * 计算时间周期
     *
     * @param date1
     * @param date2
     * @return
     * @throws ParseException
     */
    public static double getCycle(String date1, String date2) throws ParseException {
        long nd = 1000 * 24 * 60 * 60;
        String[] split1 = date1.split(" ");
        String[] split2 = date2.split(" ");
        Date d1 = dayFormat.parse(split1[0]);
        Date d2 = dayFormat.parse(split2[0]);
        double d = (double) (int) ((d2.getTime() - d1.getTime()) / nd);
        double min1 = split1[1].equals("PM") ? 1 : 0.5;
        double min2 = split2[1].equals("PM") ? 1 : 0.5;
        return d + (min2 - min1);
    }

    /**
     * 时间相减获取天数
     *
     * @param date1
     * @param date2
     * @return
     */
    public static long getDateNum(Date date1, Date date2) {
        long nd = 1000 * 24 * 60 * 60;
        return (date2.getTime() - date1.getTime()) / nd;
    }

    /**
     * 判断选择的日期是否是指定日期所在月份
     *
     * @param date1 需要判断的月份
     * @param date2 指定的日期
     * @return
     */
    public static boolean isThisMonth(Date date1, Date date2) {
        return isThisTime(date1, date2, "yyyy-MM");
    }

    /**
     * @param date1
     * @param date2
     * @param pattern
     * @return
     */
    private static boolean isThisTime(Date date1, Date date2, String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        String param1 = sdf.format(date1);
        String param2 = sdf.format(date2);
        if (param1.equals(param2)) {
            return true;
        }
        return false;
    }

    /**
     * 获取指定日期所在月份开始的时间戳
     *
     * @param date 指定日期
     * @return long 毫秒值
     */
    public static Long getMonthBegin(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);

        //设置为1号,当前日期既为本月第一天
        c.set(Calendar.DAY_OF_MONTH, 1);
        //将小时至0
        c.set(Calendar.HOUR_OF_DAY, 0);
        //将分钟至0
        c.set(Calendar.MINUTE, 0);
        //将秒至0
        c.set(Calendar.SECOND, 0);
        //将毫秒至0
        c.set(Calendar.MILLISECOND, 0);
        // 获取本月第一天的时间戳
        return c.getTimeInMillis();
    }

    /**
     * @param date
     * @param n    n为月份偏移,向前或后转移多少月
     * @return
     */
    public static Long getMonthBegin(Date date, int n) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int i = c.get(Calendar.MONTH);
        c.set(Calendar.MONTH, i + n);//这里要判断跨年

        //设置为1号,当前日期既为本月第一天
        c.set(Calendar.DAY_OF_MONTH, 1);
        //将小时至0
        c.set(Calendar.HOUR_OF_DAY, 0);
        //将分钟至0
        c.set(Calendar.MINUTE, 0);
        //将秒至0
        c.set(Calendar.SECOND, 0);
        //将毫秒至0
        c.set(Calendar.MILLISECOND, 0);

        // 获取本月第一天的时间戳
        return c.getTimeInMillis();
    }

    /**
     * 获取指定日期所在月份结束的时间戳
     *
     * @param date 指定日期
     * @return long 毫秒值
     */
    public static Long getMonthEnd(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);

        //设置为当月最后一天
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        //将小时至23
        c.set(Calendar.HOUR_OF_DAY, 23);
        //将分钟至59
        c.set(Calendar.MINUTE, 59);
        //将秒至59
        c.set(Calendar.SECOND, 59);
        //将毫秒至999
        c.set(Calendar.MILLISECOND, 999);
        // 获取本月最后一天的时间戳
        return c.getTimeInMillis();

    }

    /**
     * 获取指定日期所在周的第一天(中国时间,周一)
     *
     * @param date
     * @return long 毫秒值
     */
    public static Long getWeekBegin(Date date) {
        Calendar ins = Calendar.getInstance();
        ins.setTime(date);
        int i = ins.get(Calendar.DAY_OF_WEEK);
        if (i == 1) {
            date = new Date(date.getTime() - 24 * 60 * 60 * 1000l);
        }

        Calendar c = Calendar.getInstance();
        c.setTime(date);

        //设置日期所在周的第一天(世界时间 周日)
        c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        //将小时至0
        c.set(Calendar.HOUR_OF_DAY, 0);
        //将分钟至0
        c.set(Calendar.MINUTE, 0);
        //将秒至0
        c.set(Calendar.SECOND, 0);
        //将毫秒至0
        c.set(Calendar.MILLISECOND, 0);
        // 返回中国时间的第一天(世界时间的后一天)
        return c.getTimeInMillis() + 1000l * 60 * 60 * 24;
    }

    /**
     * @param date
     * @param n    n为周偏移,向前或后转移多少周
     * @return
     */
    public static Long getWeekBegin(Date date, int n) {
        Calendar ins = Calendar.getInstance();
        ins.setTime(date);
        int i = ins.get(Calendar.DAY_OF_WEEK);
        if (i == 1) {
            date = new Date(date.getTime() - 24 * 60 * 60 * 1000L);
        }

        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int i1 = c.get(Calendar.WEEK_OF_MONTH);
        c.set(Calendar.WEEK_OF_MONTH, i1 + n);

        //设置日期所在周的第一天(世界时间 周日)
        c.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        //将小时至0
        c.set(Calendar.HOUR_OF_DAY, 0);
        //将分钟至0
        c.set(Calendar.MINUTE, 0);
        //将秒至0
        c.set(Calendar.SECOND, 0);
        //将毫秒至0
        c.set(Calendar.MILLISECOND, 0);
        // 返回中国时间的第一天(世界时间的后一天)
        return c.getTimeInMillis() + 1000l * 60 * 60 * 24;
    }

    /**
     * 获取指定日期所在周的最后一天(中国时间,周末)
     *
     * @param date
     * @return long 毫秒值
     */
    public static Long getWeekEnd(Date date) {
        Calendar ins = Calendar.getInstance();
        ins.setTime(date);
        int i = ins.get(Calendar.DAY_OF_WEEK);
        if (i == 1) {
            date = new Date(date.getTime() - 24 * 60 * 60 * 1000l);
        }

        Calendar c = Calendar.getInstance();
        c.setTime(date);

        //将小时至23
        c.set(Calendar.HOUR_OF_DAY, 23);
        //将分钟至59
        c.set(Calendar.MINUTE, 59);
        //将秒至59
        c.set(Calendar.SECOND, 59);
        //将毫秒至999
        c.set(Calendar.MILLISECOND, 999);
        // 返回中国时间的最后一天(世界时间的后一天)
        return c.getTimeInMillis() + 1000l * 60 * 60 * 24;
    }

    /**
     * 获取指定日期所在天的开始
     *
     * @param date
     * @return long 毫秒值
     */
    public static Date getOneDayStartDate(Date date) {
        Calendar ins = Calendar.getInstance();
        ins.setTime(date);
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        //将小时至0
        c.set(Calendar.HOUR_OF_DAY, 0);
        //将分钟至0
        c.set(Calendar.MINUTE, 0);
        //将秒至0
        c.set(Calendar.SECOND, 0);
        //将毫秒至0
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /**
     * 获取指定日期所在天的结束时间
     *
     * @param date
     * @return long 毫秒值
     */
    public static Date getOneDayEndDate(Date date) {
        Calendar ins = Calendar.getInstance();
        ins.setTime(date);
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        //将小时至23
        c.set(Calendar.HOUR_OF_DAY, 23);
        //将分钟至59
        c.set(Calendar.MINUTE, 59);
        //将秒至59
        c.set(Calendar.SECOND, 59);
        //将毫秒至999
        c.set(Calendar.MILLISECOND, 999);
        return c.getTime();
    }

    /**
     * 判断指定字符串是不是指定格式的时间格式
     *
     * @param str       要判断的字符串
     * @param formatStr 格式 yyyy-MM-dd  yyyy-MM-dd HH:mm:ss
     * @return
     */
    public static boolean isValidDate(String str, String formatStr) {
        boolean convertSuccess = true;
        // 指定日期格式为四位年/两位月份/两位日期，注意yyyy/MM/dd区分大小写；
        SimpleDateFormat format = new SimpleDateFormat(formatStr);
        try {
            // 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
            format.setLenient(false);
            format.parse(str);
        } catch (ParseException e) {
            // e.printStackTrace();
            // 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
            convertSuccess = false;
        }
        return convertSuccess;
    }

    /**
     * 判断是否在指定时间段内,支持跨天 字符串格式需要是 12:12
     *
     * @param target 目标时间点 00:00
     * @param begin  开始时间点 00:00
     * @param end    结束时间点 00:00
     * @return default false
     */
    public static boolean isInTimeRange(String target, String begin, String end) {
        try {
            int set = Integer.valueOf(target.replaceAll(":", ""));
            int beginValue = Integer.valueOf(begin.replaceAll(":", ""));
            int endValue = Integer.valueOf(end.replaceAll(":", ""));
            if (beginValue > endValue) {
                return set < endValue || set > beginValue;
            } else {
                return set > beginValue && set < endValue;
            }
        } catch (Exception e) {
            logger.error("判断是否在指定时间段内,解析错误,默认false target:{} begin:{} end:{}", target, begin, end);
            return false;
        }
    }

    /**
     * 注意:使用时需要确认是否符合日期格式
     * 支持时间戳
     * yyyy-MM-dd HH:mm:ss
     * yyyy-MM-ddTHH:mm:ss
     * 全数字默认认为时间戳
     * @param dataStr
     * @return
     */
    public static Date parseDate(String dataStr) throws ParseException {
        String reg = "(\\d{4}-\\d{1,2}-\\d{1,2}[T| ]?\\d{1,2}:\\d{1,2}:\\d{1,2})";
        Pattern pattern = Pattern.compile(reg);
        Matcher matcher = pattern.matcher(dataStr);
        if (matcher.find()) {
            String group = matcher.group(1);
            if(group.contains("T")){
                return tFormat1.parse(group);
            }else {
                return format1.parse(group);
            }
        } else if (dataStr.matches("\\d*")) { //时间戳
            return new Date(Long.parseLong(dataStr));
        } else{
            throw new RuntimeException("暂不支持的日期类型");
        }
    }

    public static void main(String[] args) throws ParseException {
        System.out.println(format1.format(parseDate("1992-01-02 22:22:22.1231-8:00asds")));
        System.out.println(format1.format(parseDate("1992-01-02T22:22:22.1231-8:00asds")));
        System.out.println(format1.format(parseDate("1587977013842")));
        {
            Long weekBegin = getWeekBegin(new Date());
            System.out.println(weekBegin);
            Long weekBegin1 = getWeekBegin(new Date(System.currentTimeMillis() + (1000L * 60 * 60 * 24 * 7)));
            System.out.println(weekBegin1);
            Long weekBegin2 = getWeekBegin(new Date(System.currentTimeMillis() + (1000L * 60 * 60 * 24 * 7 * 2)));
            System.out.println(weekBegin2);
        }
        {
            Long weekBegin = getMonthBegin(new Date(), 10);
            System.out.println(weekBegin);
        }
        {
            Long weekBegin = getWeekBegin(new Date(), 0);
            System.out.println(weekBegin);
            Long weekBegin1 = getWeekBegin(new Date(), 1);
            System.out.println(weekBegin1);
            Long weekBegin2 = getWeekBegin(new Date(), 2);
            System.out.println(weekBegin2);
        }
        {
            System.out.println(isInTimeRange("00:00", "21:12", "01:11"));
        }

    }
}
