package cn.caijiajia.aresjob.collectionchannel.dao;

import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushAssistBatchResultDiMapper;
import org.apache.ibatis.annotations.Param;

/**
 * AdsAppCollectPushAssistBatchResultDiDAO
 *
 * @author shijianpeng
 */
public interface AdsAppCollectPushAssistBatchResultDiDAO extends AdsAppCollectPushAssistBatchResultDiMapper {

    /**
     * 根据批次号、租户Code、批次状态查询
     *
     * @param batchNo     批次号
     * @param tenantCode  租户Code
     * @param batchStatus 批次状态
     * @return int
     */
    int countByParam(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode, @Param("batchStatus") String batchStatus);

}