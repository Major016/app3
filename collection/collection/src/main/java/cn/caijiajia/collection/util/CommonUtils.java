package cn.caijiajia.collection.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Created by xuhualong on 16/4/18.
 */
public class CommonUtils {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public static String firstUpper(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public static String firstLower(String str) {
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }


    public static String getBatchNo(Date date){

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
        String batchNo = simpleDateFormat.format(date) + "001";
        return batchNo;

    }

    public static Integer convertPenny(BigDecimal amount) {
        if (amount == null) {
            return null;
        }
        return amount.multiply(HUNDRED).intValue();
    }

    public static BigDecimal convertYuan(Integer amount) {
        if (amount == null) {
            return null;
        }
        return new BigDecimal(amount).divide(HUNDRED, 2, BigDecimal.ROUND_HALF_UP);
    }

    public static BigDecimal rateCalculate(Integer num, Integer denom) {
        if (num == null || denom == null || num == 0 || denom == 0) {
            return new BigDecimal(0.00);
        }
        BigDecimal result = new BigDecimal(num).divide(new BigDecimal(denom), 4, RoundingMode.HALF_UP);
        return result.compareTo(new BigDecimal("9.9999")) == 1
                ? new BigDecimal("9.9999")
                : result;
    }

    public static BigDecimal rateCalculate(BigDecimal num, BigDecimal denom) {
        if (num == null || denom == null ||
                num.compareTo(new BigDecimal("0.00")) == 0 ||
                denom.compareTo(new BigDecimal("0.00")) == 0) {
            return new BigDecimal("0.00");
        }
        BigDecimal result = num.divide(denom, 4, RoundingMode.HALF_UP);
        return result.compareTo(new BigDecimal("9.9999")) == 1
                ? new BigDecimal("9.9999")
                : result;
    }

    public static BigDecimal fenToYuan(Integer amount) {
        return BigDecimal.valueOf(amount / 100D).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static String desensitize(String str) {
        StringBuilder desStr = new StringBuilder("");
        desStr.append(str.substring(0, 4));
        for (int i=4; i<str.length()-4; i++) {
            desStr.append("*");
        }
        desStr.append(str.substring(str.length()-4, str.length()));
        return desStr.toString();
    }

    public static String replaceStr(String str, List<String> regs) {
        for (int i = 0; i < regs.size(); i++) {
            str = str.replaceAll(regs.get(i), "");
        }

        return str;
    }

    /**
     *
     * @author changyong
     * @date 2018/11/23 | 下午1:57
     *
     * @Description:
     *  数据脱敏
     * @param:
     * @return:
     */
    public static String delSensitive(String input, int index, int length) {
        StringBuffer sb = new StringBuffer();
        sb.append(input.substring(0, index));
        for (int i = 0; i < length; i++){
            sb.append("*");
        }
        sb.append(input.substring(length + index));
        return sb.toString();
    }

    /**
     * 主线程休眠
     *
     * @param millis
     */
    public static void pauseNicely(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
        }
    }


    /**
     * 随录字段转转字符型处理
     */
    public static String qaMysqlColumn2String(Object object) {
        if (object != null) {
            return object.toString();
        }
        return "";
    }

    /**
     * 判断奇偶
     *
     * @param num 数字
     * @return true or false
     */
    public static boolean isOdd(int num) {
        return (num & 1) == 1;
    }

    /**
     * 时间倒叙排序
     *
     * @param c1 时间1
     * @param c2 时间2
     * @return 排序结果
     */
    public static int timeSortDesc(Long c1, Long c2) {
        if (c1 == null) {
            return 1;
        }
        if (c2 == null) {
            return -1;
        }
        return c2.compareTo(c1);
    }
}
