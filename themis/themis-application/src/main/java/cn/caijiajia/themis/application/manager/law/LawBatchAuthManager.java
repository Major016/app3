package cn.caijiajia.themis.application.manager.law;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * The type Law batch auth manager.
 *
 * @Author dengyuanshuai
 * @Description 批次权限
 * @Date 2023 /9/14
 */
@Service
@Slf4j
public class LawBatchAuthManager {

    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;

    /**
     * 批次权限check
     *
     * @param companyCode the company code
     */
    public void checkBatchAuth(String companyCode) {
        SysUserBO userBO = UserContext.get();
        // 本人
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.BATCH_AUTH_ERROR.getCode(), ResponseCode.BATCH_AUTH_ERROR.getMsg());
        }
        // 当前机构以及子机构
        List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
        if (userRoleDataAuthManger.isDataAuthDepartment() && !dataAuthCompanyCode.contains(companyCode)) {
            throw new CjjClientException(ResponseCode.BATCH_AUTH_ERROR.getCode(), ResponseCode.BATCH_AUTH_ERROR.getMsg());
        }
    }
}