package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.FeeCheckInfoMiddleMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfoMiddle;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface FeeCheckInfoMiddleDAO extends FeeCheckInfoMiddleMapper {

    void batchSaveExtraInfo(@Param("insertList") List<FeeCheckInfoMiddle> insertList);

    void batchUpdateExtraInfo(@Param("updateList") List<FeeCheckInfoMiddle> updateList);

    /**
     * 批量更新
     *
     * @param updateList updateList
     * @return int
     */
    int batchUpdate(@Param("updateList") List<FeeCheckInfoMiddle> updateList);

    /**
     * 根据状态分片查询
     *
     * @param status        状态
     * @param shardingTotal 总分片数
     * @param shardingItem  当前分片
     * @param bizScene 业务场景
     * @param date updatedAt
     * @return List<Long>
     */
    List<Long> selectIdByStatus(@Param("status") Integer status,
                                @Param("shardingTotal") Integer shardingTotal,
                                @Param("shardingItem") Integer shardingItem,
                                @Param("bizScene") String bizScene,
                                @Param("updatedAt") Date date);
}
