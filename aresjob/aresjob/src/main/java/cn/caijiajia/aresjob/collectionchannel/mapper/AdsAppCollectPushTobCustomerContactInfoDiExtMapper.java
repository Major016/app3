package cn.caijiajia.aresjob.collectionchannel.mapper;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdsAppCollectPushTobCustomerContactInfoDiExtMapper {
    List<Long> queryAllId(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode);

    List<Long> queryAllIdBySharding(@Param("batchNo") String batchNo,
                                    @Param("tenantCode") String tenantCode,
                                    @Param("shardingTotal") int shardingTotal,
                                    @Param("shardingItem") int shardingItem);

    Long findMaxIdByBatchNo(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode);

    Long findMinIdByBatchNo(@Param("batchNo") String batchNo, @Param("tenantCode") String tenantCode);

}