package cn.caijiajia.collection.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 身份证计算
 */
public class IdNoUtils {

    // 识别年龄
    public static int idNOToAge(String idNO){
        int leh = idNO.length();
        String dates="";
        if (leh == 18) {
            dates = idNO.substring(6, 10);
            SimpleDateFormat df = new SimpleDateFormat("yyyy");
            String year=df.format(new Date());
            return Integer.parseInt(year)-Integer.parseInt(dates);
        }else{
            dates = idNO.substring(6, 8);
            return Integer.parseInt(dates);
        }
    }

    // 识别性别，0：女，1：男
    public static int idNOToSex(String idNO){
        int leh = idNO.length();
        if (leh == 18) {
            return Integer.parseInt(idNO.substring(16).substring(0, 1)) % 2;
        }else{
            return Integer.parseInt(idNO.substring(14, 15)) % 2;
        }
    }

    public static String idNoToSex(String idNO) {
        if (idNO == null || (idNO.length() != 15 && idNO.length() != 18)) {
            return null;
        }
        //身份证辨识位，15位的是最后一个数字，18位的是倒是第二个数字，奇男，偶女
        String distinguishStr;
        if (idNO.length() == 15) {
            distinguishStr = idNO.substring(14);
        } else {
            distinguishStr = idNO.substring(16, 17);
        }
        return Integer.valueOf(distinguishStr) % 2 == 0 ? "女" : "男";
    }

    public static void main(String[] args) {
        System.out.println(idNOToSex("371324198004043816"));
    }

}
