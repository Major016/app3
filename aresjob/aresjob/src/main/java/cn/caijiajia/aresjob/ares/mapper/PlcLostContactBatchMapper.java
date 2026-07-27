package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcLostContactBatch;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface PlcLostContactBatchMapper {

    /**
     * 根据主键查询
     */
    PlcLostContactBatch selectByPrimaryKey(Long id);

    /**
     * 根据批次号查询
     */
    PlcLostContactBatch selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 查询处理中的批次(支持分片)
     *
     * @param status          状态
     * @param submitTimeAfter 送修时间晚于此时间
     * @param shardingTotal   分片总数
     * @param shardingItem    当前分片索引
     * @param lastId          最后查询的id
     * @param limit           每页数量
     */
    List<PlcLostContactBatch> selectProcessingBatches(@Param("status") String status,
                                                      @Param("submitTimeAfter") Date submitTimeAfter,
                                                      @Param("shardingTotal") Integer shardingTotal,
                                                      @Param("shardingItem") Integer shardingItem,
                                                      @Param("lastId") Long lastId,
                                                      @Param("limit") Integer limit);

    /**
     * 根据主键选择性更新
     */
    int updateByPrimaryKeySelective(PlcLostContactBatch record);

    /**
     * 插入记录
     */
    int insert(PlcLostContactBatch record);

    /**
     * 选择性插入记录
     */
    int insertSelective(PlcLostContactBatch record);
}