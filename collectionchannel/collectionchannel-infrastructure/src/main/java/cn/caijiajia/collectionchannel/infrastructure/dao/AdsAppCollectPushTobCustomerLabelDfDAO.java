package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.AdsAppCollectPushTobCustomerLabelDfMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Ads app collect push tob customer label df dao.
 */
@Repository
public interface AdsAppCollectPushTobCustomerLabelDfDAO extends AdsAppCollectPushTobCustomerLabelDfMapper {

    /**
     * 根据cuid、key、tenantCode查询
     *
     * @param cuid       cuid
     * @param key        key
     * @param tenantCode tenantCode
     * @return String string
     */
    String selectValueByUidAndKey(@Param("cuid") String cuid, @Param("key") String key, @Param("tenantCode") String tenantCode);

}