package cn.caijiajia.aresjob.collectionengine.dao;

import cn.caijiajia.aresjob.collectionengine.mapper.CollectionCaseInfoMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * CollectionCaseInfoDAO
 */
public interface CollectionCaseInfoDAO extends CollectionCaseInfoMapper {
    /**
     * 根据batchNo和分片参数查询id
     * @param batchNo           batchNo
     * @param shardingTotal     shardingTotal
     * @param shardingItem      shardingItem
     * @return List<Long>
     */
    List<Long> selectByBatchNoAndSharding(@Param("batchNo")String batchNo, @Param("shardingTotal")Integer shardingTotal, @Param("shardingItem") Integer shardingItem);

    /**
     * 根据batchNo查询总数
     * @param batchNo batchNo
     * @return Long
     */
    Long countByBatchNo(@Param("batchNo") String batchNo);
}