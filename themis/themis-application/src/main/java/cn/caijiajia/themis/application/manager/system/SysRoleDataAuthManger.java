package cn.caijiajia.themis.application.manager.system;

import cn.caijiajia.aresplus.dto.enums.DataAuthType;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * UserRoleDataAuthManger
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SysRoleDataAuthManger {

    /**
     * 是否是全部
     *
     * @return boolean true 是 false 否
     */
    public boolean isDataAuthAll() {
        SysUserBO sysUserBO = UserContext.get();
        if (sysUserBO == null) {
            return false;
        }
        // 全部
        return DataAuthType.ALL.name().equals(sysUserBO.getDataAuth());
    }

    /**
     * 是否是当前机构及子机构
     *
     * @return boolean true 是 false 否
     */
    public boolean isDataAuthDepartment() {
        SysUserBO sysUserBO = UserContext.get();
        if (sysUserBO == null) {
            return false;
        }
        // 当前机构及子机构
        return DataAuthType.DEPARTMENT.name().equals(sysUserBO.getDataAuth());
    }

    /**
     * 是否是本人
     *
     * @return boolean true 是 false 否
     */
    public boolean isDataAuthSelf() {
        SysUserBO sysUserBO = UserContext.get();
        if (sysUserBO == null) {
            return false;
        }
        // 本人
        return DataAuthType.SELF.name().equals(sysUserBO.getDataAuth());
    }

    /**
     * 根据数据权限，判断公司Code是否具有权限
     *
     * @param companyCode 公司Code
     */
    public void isCompanyCodeAuth(String companyCode) {
        // 全部
        if (this.isDataAuthAll()) {
            return;
        }
        // 当前机构及子机构
        if (this.isDataAuthDepartment()) {
            SysUserBO sysUserBO = UserContext.get();
            // 当前机构及子机构
            List<String> dataAuthCompanyCodeList = sysUserBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCodeList)) {
                throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
            }
            // 判断是否具有权限
            if (!dataAuthCompanyCodeList.contains(companyCode)) {
                throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
            }
            return;
        }
        // 本人
        if (this.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
        }
        throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
    }

    /**
     * 根据数据权限获取公司Code
     *
     * @param companyCode 公司Code
     * @return List<String>
     */
    public List<String> getCompanyCodeList(String companyCode) {
        // 全部
        if (this.isDataAuthAll()) {
            if (StringUtils.isBlank(companyCode)) {
                return new ArrayList<>();
            }
            return Collections.singletonList(companyCode);
        }
        // 当前机构及子机构
        if (this.isDataAuthDepartment()) {
            SysUserBO sysUserBO = UserContext.get();
            List<String> dataAuthCompanyCodeList = sysUserBO.getDataAuthCompanyCode();
            // 判断是否具有权限
            if (CollectionUtils.isEmpty(dataAuthCompanyCodeList)) {
                throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
            }
            if (StringUtils.isNotBlank(companyCode)) {
                // 判断是否具有权限
                if (!dataAuthCompanyCodeList.contains(companyCode)) {
                    throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
                }
                return Collections.singletonList(companyCode);
            }
            return new ArrayList<>(dataAuthCompanyCodeList);
        }
        // 本人
        if (this.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
        }
        throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
    }

    /**
     * 根据数据权限获取公司Code
     *
     * @return List<String>
     */
    public List<String> getCompanyCodeList() {
        // 全部
        if (this.isDataAuthAll()) {
            return Collections.emptyList();
        }
        // 当前机构及子机构
        if (this.isDataAuthDepartment()) {
            SysUserBO sysUserBO = UserContext.get();
            List<String> dataAuthCompanyCodeList = sysUserBO.getDataAuthCompanyCode();
            // 判断是否具有权限
            if (CollectionUtils.isEmpty(dataAuthCompanyCodeList)) {
                throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
            }
            return new ArrayList<>(dataAuthCompanyCodeList);
        }
        // 本人
        if (this.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
        }
        throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
    }

    /**
     * 根据数据权限，获取可看的用户Id
     *
     * @return List<Long>
     */
    public List<Long> getDataAuthUserId() {
        // 全部
        if (this.isDataAuthAll()) {
            return Collections.emptyList();
        }
        // 当前机构及子机构
        SysUserBO sysUserBO = UserContext.get();
        List<Long> dataAuthUserId = sysUserBO.getDataAuthUserId();
        if (this.isDataAuthDepartment()) {
            // 判断是否具有权限
            if (CollectionUtils.isEmpty(dataAuthUserId)) {
                throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
            }
            return dataAuthUserId;
        }
        // 本人
        if (this.isDataAuthSelf()) {
            return dataAuthUserId;
        }
        throw new CjjClientException(ResponseCode.DATA_AUTH_ERROR.getCode(), ResponseCode.DATA_AUTH_ERROR.getMsg());
    }

}
