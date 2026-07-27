package cn.fintecher.fplms.common.context;

import cn.fintecher.fplms.common.model.UserModel;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: UserContext
 *
 * @author: feiyang.duan
 * @date: 2022/9/21 6:09 PM
 * @description: 用户上下文
 */
public class UserContext {

    private static final ThreadLocal<UserModel> USER_MODEL = new ThreadLocal<>();

    /**
     * setUserModel
     * @param userModel
     */
    public static void setUserModel(UserModel userModel) {
        USER_MODEL.set(userModel);
    }

    /**
     * getUserModel
     * @return
     */
    public static UserModel getUserModel() {
        return USER_MODEL.get();
    }

    /**
     * clearThreadLocal
     */
    public static void clearThreadLocal() {
        USER_MODEL.remove();
    }

}
