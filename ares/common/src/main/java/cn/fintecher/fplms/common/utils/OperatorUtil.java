package cn.fintecher.fplms.common.utils;

import cn.fintecher.fplms.common.model.UserModel;
import org.apache.commons.lang3.StringUtils;

/**
 * @Author: qijigui
 * @Date: 2018-09-06 18:12
 * @Description:
 */
public class OperatorUtil {

    /**
     * 是否是超级管理员
     *
     * @param userModel
     * @return
     */
    public static Boolean isAdministrator(UserModel userModel) {
        return StringUtils.isBlank(userModel.getHandCode());
    }

}
