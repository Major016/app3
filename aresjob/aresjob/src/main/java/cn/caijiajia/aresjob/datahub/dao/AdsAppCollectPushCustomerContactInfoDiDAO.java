package cn.caijiajia.aresjob.datahub.dao;

import cn.caijiajia.aresjob.datahub.mapper.AdsAppCollectPushCustomerContactInfoDiMapper;
import org.apache.ibatis.annotations.Param;
import retrofit2.http.Query;

import java.math.BigInteger;
import java.util.List;

/**
 * AdsAppCollectPushCustomerContactInfoDiDAO
 */
public interface AdsAppCollectPushCustomerContactInfoDiDAO extends AdsAppCollectPushCustomerContactInfoDiMapper {

    /**
     * 根据批次号查询该节点对应的id
     * @param batchNo batchNo
     * @return BigInteger
     **/

    BigInteger findMaxIdBybatchNo(@Param("batchNo") String batchNo);
    /**
     * 根据批次号查询该节点对应的id
     * @param batchNo batchNo
     * @return BigInteger
     **/
    BigInteger findMinIdBybatchNo(@Param("batchNo")String batchNo);

    /**
     * 获取batchNo下的总数
     * @param batchNo batchNo
     * @return Long
     */
    Long countByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据batchNo和分片查询对应的id
     * @param batchNo           batchNo
     * @param shardingTotal     shardingTotal
     * @param shardingItem      shardingItem
     * @return List<Integer>
     */
    List<Integer> selectByBatchNoAndSharding(@Param("batchNo")String batchNo, @Param("shardingTotal") Integer shardingTotal, @Param("shardingItem") Integer shardingItem);
}
