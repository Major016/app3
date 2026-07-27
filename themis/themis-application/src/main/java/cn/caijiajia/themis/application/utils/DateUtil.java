package cn.caijiajia.themis.application.utils;

import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.util.Date;

/**
 * @author qiumingli
 * @date 2024/8/7
 * @description 日期工具类
 */
public class DateUtil {

    public static final String YMD2 = "yyyy-MM-dd";

    public static final DateTimeFormatter YMD_FORMATTER2 = DateTimeFormat.forPattern(YMD2);

    /**
     * 获取执行时间
     * @param dateStr dateStr
     * @return Date
     */
    public static Date getExecuteDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            return DateTime.parse(dateStr, YMD_FORMATTER2).toDate();
        }
        return DateTime.now().withTimeAtStartOfDay().toDate();
    }
}
