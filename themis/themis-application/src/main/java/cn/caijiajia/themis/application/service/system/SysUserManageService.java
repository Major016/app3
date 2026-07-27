package cn.caijiajia.themis.application.service.system;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.user.manage.UserIdPhotoReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserIdPhotoUploadReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageInfoReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageListReq;
import cn.caijiajia.aresplus.dto.resp.userManage.UserManageInfoResp;
import cn.caijiajia.aresplus.dto.resp.userManage.UserManageListResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.BusinessType;
import cn.caijiajia.themis.application.converter.system.SysUserConverter;
import cn.caijiajia.themis.application.manager.general.MedCenterOperatingTenantManager;
import cn.caijiajia.themis.dto.req.system.MedUserMangeListReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * SysUserManageService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SysUserManageService {
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private MedCenterOperatingTenantManager medCenterOperatingTenantManager;
    @Resource
    private SysUserConverter sysUserConverter;

    /**
     * 获取调解用户管理列表
     *
     * @param req req
     * @return PageResp<UserManageListResp>
     */
    public PageResp<UserManageListResp> getMedUserManageList(MedUserMangeListReq req) {
        // TODO
        String operatingTenant = medCenterOperatingTenantManager.getOperatingTenantByMedCenter(req.getMedCenterCode());
        if(StringUtils.isEmpty(operatingTenant)){
            log.info("getMedUserManageList：未找到机构对应的运营租户，medCode：" + req.getMedCenterCode());
            return PageResp.empty();
        }
        UserManageListReq request = sysUserConverter.toUserManageListReq(req);
        // 默认只查询调解
        request.setBusinessType(BusinessType.MEDIATION.name());
        request.setTenantCode(operatingTenant);
        // 查询管理用户列表
        PageResponse<UserManageListResp> pageResponse = systemBasisFeignClient.getUserManageList(request);
        if (pageResponse == null) {
            // 空
            return PageResp.empty();
        }
        // 数据转化
        return PageResp.of(pageResponse.getTotalElements(), pageResponse.getTotalPages(), pageResponse.getContent());
    }

    /**
     * 获取用户管理详情
     *
     * @param req req
     * @return UserManageInfoResp
     */
    public UserManageInfoResp getMedUserManageInfo(UserManageInfoReq req) {
        // 获取用户管理详情
        return systemBasisFeignClient.getUserManageInfo(req);
    }

    /**
     * 用户证件照保存【新增or更新】
     *
     * @param req req
     */
    public void uploadMedUserIdPhoto(UserIdPhotoUploadReq req) {
        // 用户证件照保存【新增or更新】
        systemBasisFeignClient.uploadUserIdPhoto(req);
    }

    /**
     * 获取调解员证件照
     *
     * @param req req
     * @return FileInfo
     */
    public FileInfo getMedUserIdPhoto(UserIdPhotoReq req) {
        // 获取调解员证件照
        return systemBasisFeignClient.getUserIdPhoto(req);
    }

}
