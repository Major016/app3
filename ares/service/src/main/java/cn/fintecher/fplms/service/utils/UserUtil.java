package cn.fintecher.fplms.service.utils;

import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.fintecher.fplms.common.model.UserModel;

/**
 * 用户工具类
 *
 * @author shijianpeng
 */
public class UserUtil {

    /**
     * 组装基础用户信息
     *
     * @param userModel userModel
     * @return BaseUserModel
     */
    public static BaseUserModel getSimpleBaseUserModel(UserModel userModel) {
        return BaseUserModel.builder()
                .userId(userModel.getUserId())
                .userName(userModel.getUserName())
                .realName(userModel.getRealName())
                .deptId(userModel.getDeptId())
                .departmentType(INameConvertEnumUtils.convertToEnum(DepartmentType.class, userModel.getDepartmentType() != null ? userModel.getDepartmentType().name() : null))
                .selectTenantCode(userModel.getSelectTenantCode())
                .build();
    }

    /**
     * 组装全的用户信息
     *
     * @param userModel userModel
     * @return BaseUserModel
     */
    public static BaseUserModel getFullUserModel(UserModel userModel) {
        return BaseUserModel.builder()
                .userId(userModel.getUserId())
                .userName(userModel.getUserName())
                .realName(userModel.getRealName())
                .deptId(userModel.getDeptId())
                .departmentType(INameConvertEnumUtils.convertToEnum(DepartmentType.class, userModel.getDepartmentType() != null ? userModel.getDepartmentType().name() : null))
                .selectTenantCode(userModel.getSelectTenantCode())
                .deptInAllUserId(userModel.getDeptInAllUserId())
                .deptAllUserId(userModel.getDeptAllUserId())
                .build();
    }

}