package cn.caijiajia.themis.infrastructure.collectionchannel.dao;

import cn.caijiajia.themis.infrastructure.collectionchannel.mapper.AdsAppCollectPushMedBatchResultDfMapper;
import org.apache.ibatis.annotations.Param;

/**
 * AdsAppCollectPushMedBatchResultDfDAO
 *
 * @author shijianpeng
 */
public interface AdsAppCollectPushMedBatchResultDfDAO extends AdsAppCollectPushMedBatchResultDfMapper {

    /**
     * 根据批次号、批次状态、渠道查询记录数
     *
     * @param batchNo     批次号
     * @param batchStatus 批次状态
     * @param channel     渠道
     * @return int
     */
    int countByBatchNoAndBatchStatusAndChannel(@Param("batchNo") String batchNo, @Param("batchStatus") String batchStatus, @Param("channel") String channel);

}