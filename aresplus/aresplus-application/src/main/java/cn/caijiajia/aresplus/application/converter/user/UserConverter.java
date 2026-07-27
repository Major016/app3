package cn.caijiajia.aresplus.application.converter.user;

import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.application.utils.PrivacyUtil;
import cn.caijiajia.aresplus.domain.bo.user.UserManageListBo;
import cn.caijiajia.aresplus.domain.bo.user.UserSimpleListBo;
import cn.caijiajia.aresplus.dto.enums.CallAssistType;
import cn.caijiajia.aresplus.dto.enums.CaseSwitchTypeEnum;
import cn.caijiajia.aresplus.dto.req.user.UserSimpleListReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageListReq;
import cn.caijiajia.aresplus.dto.resp.user.UsersByCompanyCodeResp;
import cn.caijiajia.aresplus.dto.resp.user.ViolationResultResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcViolationLevel;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.aresplus.dto.enums.Sex;
import cn.caijiajia.aresplus.dto.resp.user.UserSimpleListResp;
import cn.caijiajia.aresplus.dto.resp.userManage.*;
import cn.caijiajia.aresplus.dto.vo.system.UserVO;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcInnerssoUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserFieldConfig;
import cn.caijiajia.collectionbase.enums.BusinessType;
import cn.caijiajia.collectionbase.enums.UserStatus;
import cn.caijiajia.collectionbase.resp.GetAllUsersResponse;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * UserConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserConverter {

    /**
     * toUserManageListResp
     *
     * @param plcUser plcUser
     * @return UserManageListResp
     */
    UserManageListResp toUserManageListResp(PlcUser plcUser);

    /**
     * toMedUserManageListResp
     *
     * @param plcUser plcUser
     * @return MedUserManageListResp
     */
    MedUserManageListResp toMedUserManageListResp(PlcUser plcUser);

    /**
     * toUserManageInfoResp
     *
     * @param plcUser plcUser
     * @return UserManageInfoResp
     */
    UserManageInfoResp toUserManageInfoResp(PlcUser plcUser);

    /**
     * toUserFieldResp
     *
     * @param plcUserFieldConfig plcUserFieldConfig
     * @return UserFieldResp
     */
    UserFieldResp toUserFieldResp(PlcUserFieldConfig plcUserFieldConfig);

    /**
     * toPlcInnerssoUser
     *
     * @param plcInnerssoUser plcInnerssoUser
     * @return InnerssoUserResp
     */
    InnerssoUserResp toPlcInnerssoUser(PlcInnerssoUser plcInnerssoUser);

    /**
     * toUserSimpleListResp
     *
     * @param plcUser plcUser
     * @return UserSimpleListResp
     */
    UserSimpleListResp toUserSimpleListResp(PlcUser plcUser);

    /**
     * toUserSimpleListBo
     * @param req UserSimpleListReq
     * @return UserSimpleListBo
     */
    UserSimpleListBo toUserSimpleListBo(UserSimpleListReq req);

    /**
     * toApprovalDetailResp
     *
     * @param plcUser            plcUser
     * @param userManageListResp userManageListResp
     */
    @AfterMapping
    default void toUserManageListRespAfter(PlcUser plcUser, @MappingTarget UserManageListResp userManageListResp) {
        // 邮件
        userManageListResp.setUserEmail(PrivacyUtil.encryptEmail(plcUser.getUserEmail()));
        // 状态
        UserStatus userStatus = INameConvertEnumUtils.convertToEnum(UserStatus.class, plcUser.getUserStatus());
        if (userStatus != null) {
            userManageListResp.setUserStatusDesc(userStatus.getDesc());
        }
        // 分案开关
        String switchStateDesc = CaseSwitchTypeEnum.findDescByCode(plcUser.getCaseSwitch());
        if (StringUtils.isNotBlank(switchStateDesc)) {
            userManageListResp.setCaseSwitchDesc(switchStateDesc);
        }
        // 是否挂网
        String hangingNetFlagDesc = CommonFlag.getDescByCode(plcUser.getHangingNetFlag());
        if (StringUtils.isNotBlank(hangingNetFlagDesc)) {
            userManageListResp.setHangingNetFlagDesc(hangingNetFlagDesc);
        }
        // 证件照标记
        Long idPhotoId = plcUser.getIdPhotoId();
        CommonFlag commonFlag = idPhotoId == null ? CommonFlag.NO : CommonFlag.YES;
        userManageListResp.setIdPhotoIdFlag(commonFlag.getCode());
        userManageListResp.setIdPhotoIdFlagDesc(commonFlag.getDesc());
    }

    /**
     * toMedUserManageListResp
     *
     * @param plcUser               plcUser
     * @param medUserManageListResp medUserManageListResp
     */
    @AfterMapping
    default void toMedUserManageListRespAfter(PlcUser plcUser, @MappingTarget MedUserManageListResp medUserManageListResp) {
        // 状态
        UserStatus userStatus = INameConvertEnumUtils.convertToEnum(UserStatus.class, plcUser.getUserStatus());
        if (userStatus != null) {
            medUserManageListResp.setUserStatusDesc(userStatus.getDesc());
        }
        // 分案开关
        String switchStateDesc = CaseSwitchTypeEnum.findDescByCode(plcUser.getCaseSwitch());
        if (StringUtils.isNotBlank(switchStateDesc)) {
            medUserManageListResp.setCaseSwitchDesc(switchStateDesc);
        }
        // 是否挂网
        String hangingNetFlagDesc = CommonFlag.getDescByCode(plcUser.getHangingNetFlag());
        if (StringUtils.isNotBlank(hangingNetFlagDesc)) {
            medUserManageListResp.setHangingNetFlagDesc(hangingNetFlagDesc);
        }
    }

    /**
     * toUserManageInfoRespAfter
     *
     * @param plcUser            plcUser
     * @param userManageInfoResp userManageInfoResp
     */
    @AfterMapping
    default void toUserManageInfoRespAfter(PlcUser plcUser, @MappingTarget UserManageInfoResp userManageInfoResp) {
        // 邮件
        userManageInfoResp.setUserEmail(PrivacyUtil.encryptEmail(plcUser.getUserEmail()));
        // 是否管理员
        Short isAdmin = plcUser.getIsAdmin();
        if (isAdmin != null) {
            String isAdminDesc = CommonFlag.getDescByCodeIntValue(isAdmin.intValue());
            if (StringUtils.isNotBlank(isAdminDesc)) {
                userManageInfoResp.setIsAdminDesc(isAdminDesc);
            }
        }
        // 坐席辅助类型
        String callAssistTypeDesc = CallAssistType.findDescByCode(plcUser.getCallAssistType());
        if (StringUtils.isNotBlank(callAssistTypeDesc)) {
            userManageInfoResp.setCallAssistTypeDesc(callAssistTypeDesc);
        }
        // 用户状态
        String userStatusDesc = UserStatus.findDescByCode(plcUser.getUserStatus());
        if (StringUtils.isNotBlank(userStatusDesc)) {
            userManageInfoResp.setUserStatusDesc(userStatusDesc);
        }
        // 是否挂网
        String hangingNetFlagDesc = CommonFlag.getDescByCode(plcUser.getHangingNetFlag());
        if (StringUtils.isNotBlank(hangingNetFlagDesc)) {
            userManageInfoResp.setHangingNetFlagDesc(hangingNetFlagDesc);
        }
        // 业务类型
        String businessTypeDesc = BusinessType.getDescByCode(plcUser.getBusinessType());
        if (StringUtils.isNotBlank(businessTypeDesc)) {
            userManageInfoResp.setBusinessTypeDesc(businessTypeDesc);
        }
        // 业务类型
        String caseSwitchDesc = CaseSwitchTypeEnum.findDescByCode(plcUser.getCaseSwitch());
        if (StringUtils.isNotBlank(caseSwitchDesc)) {
            userManageInfoResp.setCaseSwitchDesc(caseSwitchDesc);
        }
    }

    /**
     * toPlcInnerssoUserAfter
     *
     * @param plcInnerssoUser  plcInnerssoUser
     * @param innerssoUserResp innerssoUserResp
     */
    @AfterMapping
    default void toPlcInnerssoUserAfter(PlcInnerssoUser plcInnerssoUser, @MappingTarget InnerssoUserResp innerssoUserResp) {
        // 邮件
        innerssoUserResp.setEmail(PrivacyUtil.encryptEmail(plcInnerssoUser.getEmail()));
        // 性别
        String sexDesc = Sex.findDescByCode(plcInnerssoUser.getSex());
        if (StringUtils.isNotBlank(sexDesc)) {
            innerssoUserResp.setSexDesc(sexDesc);
        }
        // 在离职状态
        Byte active = plcInnerssoUser.getActive();
        if (active != null) {
            String activeDesc = UserStatus.findDescByActive(active.intValue());
            if (StringUtils.isNotBlank(activeDesc)) {
                innerssoUserResp.setActiveDesc(activeDesc);
            }
        }
        // 是否二次入职
        String secondEntryDesc = CommonFlag.getDescByCodeIntValue(plcInnerssoUser.getSecondEntry());
        if (StringUtils.isNotBlank(secondEntryDesc)) {
            innerssoUserResp.setSecondEntryDesc(secondEntryDesc);
        }
    }

    /**
     * toAllUsersResponseList
     *
     * @param userList userList
     * @return List<GetAllUsersResponse> List<GetAllUsersResponse>
     */
    List<GetAllUsersResponse> toAllUsersResponseList(List<PlcUser> userList);

    /**
     * toUserVO
     *
     * @param plcUser plcUser
     * @return UserVO
     */
    UserVO toUserVO(PlcUser plcUser);

    /**
     * toViolationResultResponse
     * @param plcViolationLevel plcViolationLevel
     * @return ViolationResultResponse
     */
    ViolationResultResponse toViolationResultResponse(PlcViolationLevel plcViolationLevel);

    /**
     * toUserManageListBo
     * @param req UserManageListReq
     * @return UserManageListBo
     */
    UserManageListBo toUserManageListBo(UserManageListReq req);

    /**
     * toUsersByCompanyCodeResp
     *
     * @param plcUser plcUser
     * @return UsersByCompanyCodeResp
     */
    UsersByCompanyCodeResp toUsersByCompanyCodeResp(PlcUser plcUser);

    /**
     * toUsersByCompanyCodeRespAfter
     *
     * @param plcUser plcUser
     * @param resp UsersByCompanyCodeResp
     */
    @AfterMapping
    default void toUsersByCompanyCodeRespAfter(PlcUser plcUser, @MappingTarget UsersByCompanyCodeResp resp) {
        // 分案开关描述
        String caseSwitch = plcUser.getCaseSwitch();
        if (StringUtils.isNotBlank(caseSwitch)) {
            String switchStateDesc = CaseSwitchTypeEnum.findDescByCode(caseSwitch);
            resp.setCaseSwitchDesc(switchStateDesc);
        }

        // 状态描述
        String userStatus = plcUser.getUserStatus();
        if (StringUtils.isNotBlank(userStatus)) {
            UserStatus status = INameConvertEnumUtils.convertToEnum(UserStatus.class, userStatus);
            if (status != null) {
                resp.setUserStatusDesc(status.getDesc());
            }
        }
    }
}
