package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.TenantCaseExtInfoMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantCaseExtInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * The interface Tenant case ext info dao.
 */
@Repository
public interface TenantCaseExtInfoDAO extends TenantCaseExtInfoMapper {

    /**
     * 根据tenantCode、uid查询
     *
     * @param tenantCode tenantCode
     * @param uid        uid
     * @return TenantCaseExtInfo tenant case ext info
     */
    TenantCaseExtInfo selectByTenantCodeAndUid(@Param("tenantCode") String tenantCode, @Param("uid") String uid);


    /**
     * 根据tenantCode、uid查询
     *
     * @param tenantCode tenantCode
     * @param uid        uid
     * @return String string
     */
    @Select("select special_code from tenant_case_ext_info " +
            "where tenant_code = #{tenantCode,jdbcType=VARCHAR} and uid = #{uid,jdbcType=VARCHAR} " +
            "limit 0,1")
    String selectSpecialCodeByTenantCodeAndUid(@Param("tenantCode") String tenantCode, @Param("uid") String uid);

}
