package cn.fintecher.fplms.service.utils;

/**
 * 根据IP地址获取详细的地域信息
 *
 * 创建时间	2018年7月31日
 *
 */
public class TimeUtils {

    public static String secondsToTime(int seconds) {
        int h = seconds / 3600;            //小时
        int m = (seconds % 3600) / 60;        //分钟
        int s = (seconds % 3600) % 60;        //秒
        StringBuilder hStr = new StringBuilder();
        StringBuilder mStr = new StringBuilder();
        StringBuilder sStr = new StringBuilder();
        if (h < 10) {
            hStr.append("0");
        }
        hStr.append(h);
        if (m < 10) {
            mStr.append("0");
        }
        mStr.append(m);
        if (s < 10) {
            sStr.append("0");
        }
        sStr.append(s);
        return hStr.append(":").append(mStr).append(":").append(sStr).toString();
    }
}
