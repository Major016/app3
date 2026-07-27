package cn.fintecher.fplms.service.utils;

import lombok.experimental.UtilityClass;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * 接通率统计窗口（slot）计算工具（REQ-34649）
 *
 * <p>跟 collection / telmarketcore 仓库的同名工具同款语义，仅放在 ares 自己的 utils 包下。
 * <p>ares 这边只读 Redis（不写），主要用 {@link #calcPreviousSlotKey} 拼出"前一窗口"的 RT key 后缀。
 *
 * @author REQ-34649
 */
@UtilityClass
public class ConnectRateSlotUtil {

    /** slot key 格式：yyyyMMddHHmm */
    public static final String SLOT_FORMAT = "yyyyMMddHHmm";

    /**
     * 校验接通率统计窗口分钟数的合法性。
     *
     * <p>窗口分钟数必须满足：1 ≤ N ≤ 60 且 60 能被 N 整除（保证一小时内能切出整数个窗口）。
     *
     * @param windowMinutes 窗口分钟数
     * @throws IllegalArgumentException 窗口分钟数非法时抛出
     */
    public static void validateWindowMinutes(int windowMinutes) {
        if (windowMinutes <= 0 || windowMinutes > 60 || 60 % windowMinutes != 0) {
            throw new IllegalArgumentException(
                "rate_window_minutes must be a positive integer that divides 60 (got: " + windowMinutes + ")");
        }
    }

    /**
     * 当前时刻所在窗口的起点（向下对齐到分钟）。
     *
     * <p>例如 windowMinutes=15、now=10:23:45，返回 10:15:00。
     *
     * @param now           当前时刻
     * @param windowMinutes 窗口分钟数
     * @return 当前窗口起点（秒、毫秒置 0）
     */
    public static Date calcCurrentWindowStart(Date now, int windowMinutes) {
        validateWindowMinutes(windowMinutes);
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        int minute = cal.get(Calendar.MINUTE);
        int alignedMinute = (minute / windowMinutes) * windowMinutes;
        cal.set(Calendar.MINUTE, alignedMinute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 已完成的最近窗口的起点（即"前一窗口"，= 当前窗口起点 - windowMinutes）。
     *
     * <p>透传读取时使用，对应采集端最近一次已写入完成的窗口。
     *
     * @param now           当前时刻
     * @param windowMinutes 窗口分钟数
     * @return 前一窗口起点
     */
    public static Date calcPreviousWindowStart(Date now, int windowMinutes) {
        Date currentStart = calcCurrentWindowStart(now, windowMinutes);
        return new Date(currentStart.getTime() - windowMinutes * 60_000L);
    }

    /**
     * 已完成最近窗口的 slot key（yyyyMMddHHmm）— 透传时与采集端 Job 写入的 key 后缀一致。
     *
     * @param now           当前时刻
     * @param windowMinutes 窗口分钟数
     * @return slot key 字符串（yyyyMMddHHmm 格式）
     */
    public static String calcPreviousSlotKey(Date now, int windowMinutes) {
        return new SimpleDateFormat(SLOT_FORMAT).format(calcPreviousWindowStart(now, windowMinutes));
    }
}
