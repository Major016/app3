package cn.caijiajia.aresplus.application.utils;

import cn.hutool.core.util.RandomUtil;

public class PasswordUtil {

    private static final String pwdCode="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789~!@#$%^-+";

    /**
     * 生成密码
     * @param length
     * @return
     */
    public static final String  createPwd(int length){
        return RandomUtil.randomString(pwdCode, length);
    }
}
