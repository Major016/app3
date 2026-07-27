package cn.caijiajia.aresjob.collectionchannel.dao;

import cn.caijiajia.aresjob.collectionchannel.domain.AdsAppCollectPushAssistCaseDistributeDi;
import cn.caijiajia.aresjob.collectionchannel.mapper.AdsAppCollectPushAssistCaseDistributeDiMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AdsAppCollectPushAssistCaseDistributeDiDAO
 *
 * @author shijianpeng
 */
public interface AdsAppCollectPushAssistCaseDistributeDiDAO extends AdsAppCollectPushAssistCaseDistributeDiMapper {

    /**
     * 根据批次号和分片号查询
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @return List<String>
     */
    List<String> selectByBatchNoAndTenantCode(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode);

    /***
     * 根据参数查询
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param assistRuleCode 规则码
     * @return List<AdsAppCollectPushAssistCaseDistributeDi>
     */
    List<AdsAppCollectPushAssistCaseDistributeDi> selectByParam(@Param("batchNo") String batchNo,
                                                                @Param("tenantCode") String tenantCode,
                                                                @Param("assistRuleCode") String assistRuleCode);

}