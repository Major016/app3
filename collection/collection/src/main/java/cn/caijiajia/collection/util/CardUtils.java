package cn.caijiajia.collection.util;

import org.apache.commons.lang3.StringUtils;

/**
 * 卡号处理
 */
public class CardUtils {

    // 脱敏
    public static String desNo(String cardNo){
        if (StringUtils.isNotEmpty(cardNo)
                && cardNo.length() >= 10) {

            return cardNo.substring(0, 5) + "**********" + cardNo.substring(cardNo.length()-4);
        }

        return null;
    }

    public static void main(String[] args) {
        System.out.println(desNo("6230520400036016376"));
        System.out.println("6230520400036016376");
    }

}
