package cn.caijiajia.themis.application.manager.general;

import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCenterMappingOperatingTenantDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 调解中心、作业系统租户Code转换
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MedCenterOperatingTenantManager {
    @Resource
    private MedCenterMappingOperatingTenantDAO medCenterMappingOperatingTenantDAO;

    /**
     * 根据调解中心Code获取作业系统租户Code
     *
     * @param medCenterCode 调解中心Code
     * @return String 作业系统租户Code
     */
    @Cacheable(cacheNames = RedisCacheKey.MED_CENTER_CONVERT_TENANT, key = "#medCenterCode", unless = "#result == null")
    public String getOperatingTenantByMedCenter(String medCenterCode) {
        // 根据调解中心Code获取作业系统租户Code
        return medCenterMappingOperatingTenantDAO.selectByMedCenter(medCenterCode);
    }

    /**
     * 根据作业系统租户Code获取调解中心Code
     *
     * @param operatingSystemTenantCode 作业系统租户Code
     * @return String 调解中心Code
     */
    @Cacheable(cacheNames = RedisCacheKey.TENANT_CONVERT_MED_CENTER, key = "#operatingSystemTenantCode", unless = "#result == null")
    public String getMedCenterByOperatingTenant(String operatingSystemTenantCode) {
        // 根据作业系统租户Code获取调解中心Code
        return medCenterMappingOperatingTenantDAO.selectByOperatingTenantCode(operatingSystemTenantCode);
    }

}
