package cn.caijiajia.themis.application.manager.asset;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 资处批次鉴权
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetBatchAuthManager {
    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;

    /**
     * 批次权限check(不支持本人)
     *
     * @param companyCode the company code
     */
    public void checkBatchAuth(String companyCode) {
        SysUserBO userBO = UserContext.get();
        // 本人
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            // 不支持本人
            throw new CjjClientException(ResponseCode.BATCH_AUTH_ERROR.getCode(), ResponseCode.BATCH_AUTH_ERROR.getMsg());
        }
        // 当前机构以及子机构
        List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            // 是否有权限
            if (StringUtils.isBlank(companyCode) || !dataAuthCompanyCode.contains(companyCode)) {
                throw new CjjClientException(ResponseCode.BATCH_AUTH_ERROR.getCode(), ResponseCode.BATCH_AUTH_ERROR.getMsg());
            }
        }
    }

    /**
     * 批次权限check(支持本人)
     *
     * @param companyCode the company code
     * @param operatorId  operatorId
     */
    public void checkBatchAuth(String companyCode, Long operatorId) {
        SysUserBO userBO = UserContext.get();
        // 本人
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            if (-1L != operatorId && !userBO.getUserId().equals(operatorId)) {
                throw new CjjClientException(ResponseCode.BATCH_AUTH_ERROR.getCode(), ResponseCode.BATCH_AUTH_ERROR.getMsg());
            }
        }
        // 当前机构以及子机构
        List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
        // 是否有权限
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            // 是否有权限
            if (StringUtils.isBlank(companyCode) || !dataAuthCompanyCode.contains(companyCode)) {
                throw new CjjClientException(ResponseCode.BATCH_AUTH_ERROR.getCode(), ResponseCode.BATCH_AUTH_ERROR.getMsg());
            }
        }
    }
}