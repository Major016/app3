package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.BpoCustomerInfoMtMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoCustomerInfoMt;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Set;

/**
 * The interface Bpo customer info mt dao.
 */
@Repository
public interface BpoCustomerInfoMtDAO extends BpoCustomerInfoMtMapper {

    /**
     * 根据channelCustomerNumberSet查询
     *
     * @param tenantCode               tenantCode
     * @param batchNo                  batchNo
     * @param channelCustomerNumberSet channelCustomerNumberSet
     * @return Set<String> set
     */
    Set<String> selectByChannelCustomerNumberSet(@Param("tenantCode") String tenantCode,
                                                 @Param("batchNo") String batchNo,
                                                 @Param("channelCustomerNumberSet") Set<String> channelCustomerNumberSet);

    /**
     * 批量新增
     *
     * @param bpoCustomerInfoMts bpoCustomerInfoMts
     */
    void batchInsert(@Param("bpoCustomerInfoMts") Collection<BpoCustomerInfoMt> bpoCustomerInfoMts);

    /**
     * 批量更新
     *
     * @param bpoCustomerInfoMts bpoCustomerInfoMts
     */
    void batchUpdateByChannelCustomerNumber(@Param("bpoCustomerInfoMts") Collection<BpoCustomerInfoMt> bpoCustomerInfoMts);

}
