package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.TenantPersonalMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantPersonal;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * The interface Tenant personal dao.
 */
@Repository
public interface TenantPersonalDAO extends TenantPersonalMapper {

    /**
     * 根据uid换取channel_cust_no
     *
     * @param tenantCode tenantCode
     * @param uid        uid
     * @return String channel_uid
     */
    @Select("select channel_cust_no from tenant_personal " +
            "where tenant_code = #{tenantCode,jdbcType=VARCHAR} and uid = #{uid,jdbcType=VARCHAR} " +
            "limit 0,1")
    String selectChannelCustNoByTenantCodeAndUid(@Param("tenantCode") String tenantCode, @Param("uid") String uid);

    /**
     * 根据uid换取channel_uid
     *
     * @param tenantCode tenantCode
     * @param uid        uid
     * @return String channel_uid
     */
    @Select("select channel_uid from tenant_personal " +
            "where tenant_code = #{tenantCode,jdbcType=VARCHAR} and uid = #{uid,jdbcType=VARCHAR} " +
            "limit 0,1")
    String selectChannelUidByTenantCodeAndUid(@Param("tenantCode") String tenantCode, @Param("uid") String uid);

    /**
     * 根据uid换取channel_uid
     *
     * @param tenantCode tenantCode
     * @param uid        uid
     * @return TenantPersonal
     */
    @Select("select channel_uid, channel_cust_no from tenant_personal " +
            "where tenant_code = #{tenantCode,jdbcType=VARCHAR} and uid = #{uid,jdbcType=VARCHAR} " +
            "limit 0,1")
    @ResultMap("BaseResultMap")
    TenantPersonal selectChannelInfoByTenantCodeAndUid(@Param("tenantCode") String tenantCode, @Param("uid") String uid);
}