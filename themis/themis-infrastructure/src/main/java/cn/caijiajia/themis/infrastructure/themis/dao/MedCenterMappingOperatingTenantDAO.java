package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedCenterMappingOperatingTenantMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCenterMappingOperatingTenant;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MedCenterMappingOperatingTenantDAO
 *
 * @author shijianpeng
 */
public interface MedCenterMappingOperatingTenantDAO extends MedCenterMappingOperatingTenantMapper {

    /**
     * 根据调解中心Code查询
     *
     * @param medCenterCode 调解中心Code
     * @return String 作业系统租户Code
     */
    String selectByMedCenter(@Param("medCenterCode") String medCenterCode);

    /**
     * 根据作业系统租户查询
     *
     * @param operatingSystemTenantCode 作业系统租户Code
     * @return String 调解中心Code
     */
    String selectByOperatingTenantCode(@Param("operatingSystemTenantCode") String operatingSystemTenantCode);

    /**
     * 根据作业系统租户查询
     *
     * @param operatingSystemTenantCodeList 作业系统租户
     * @return List<MedCenterMappingOperatingTenant>
     */
    List<MedCenterMappingOperatingTenant> selectSimpleByOperatingTenantCodes(@Param("operatingSystemTenantCodeList") List<String> operatingSystemTenantCodeList);

}