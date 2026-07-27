package cn.caijiajia.themis.application.converter.system;

import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageListReq;
import cn.caijiajia.aresplus.dto.resp.user.UserSimpleListResp;
import cn.caijiajia.aresplus.dto.vo.system.UserVO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.system.MedUserMangeListReq;
import cn.caijiajia.themis.dto.resp.system.SysUserResp;
import cn.caijiajia.themis.dto.vo.system.UserSimpleVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

/**
 * SysUserConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SysUserConverter {
    /**
     * userVO2SysUserBO
     *
     * @param userVO userVO
     * @return SysUserBO
     */
    @Mappings({
            @Mapping(source = "id", target = "userId"),
            @Mapping(source = "userUid", target = "uid"),
            @Mapping(target = "dataAuth", ignore = true),
            @Mapping(target = "dataAuthCompanyCode", ignore = true),
            @Mapping(target = "deptName", ignore = true),
            @Mapping(target = "passwordOverdueDay", ignore = true),
            @Mapping(target = "roles", ignore = true),
            @Mapping(target = "token", ignore = true),
            @Mapping(target = "dataAuthDeptId", ignore = true),
            @Mapping(target = "dataAuthUserId", ignore = true)
    })
    SysUserBO userVO2SysUserBO(UserVO userVO);

    /**
     * sysUserBo2SysUserResp
     *
     * @param sysUserBO 用户
     * @return SysUserResp
     */
    SysUserResp sysUserBo2SysUserResp(SysUserBO sysUserBO);

    /**
     * toCurrentUserReq
     *
     * @param sysUserBO sysUserBO
     * @return CurrentUserReq
     */
    @Mapping(target = "deptAllUserId", source = "dataAuthUserId")
    CurrentUserReq toCurrentUserReq(SysUserBO sysUserBO);

    /**
     * toUserSimpleVO
     *
     * @param userSimpleListResp userSimpleListResp
     * @return UserSimpleVO
     */
    UserSimpleVO toUserSimpleVO(UserSimpleListResp userSimpleListResp);

    /**
     * toUserManageListReq
     * @param req MedUserMangeListReq
     * @return UserManageListReq
     */
    UserManageListReq toUserManageListReq(MedUserMangeListReq  req);

}
