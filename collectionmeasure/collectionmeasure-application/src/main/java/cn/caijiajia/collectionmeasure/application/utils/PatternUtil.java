package cn.caijiajia.collectionmeasure.application.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PatternUtil
 *
 * @author shijianpeng
 */
public class PatternUtil {
    /**
     * 邮箱
     */
    private static final Pattern EMAIL = Pattern.compile("^(\\w)+(\\.\\w+)*@(\\w)+((\\.\\w+)+)$");

    /**
     * 校验邮箱
     *
     * @param email 邮箱
     * @return boolean true 是 false 否
     */
    public static boolean checkEmail(String email) {
        Matcher matcher = EMAIL.matcher(email);
        return matcher.matches();
    }
}
