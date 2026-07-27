package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcLostContactBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 失聯修復批次表 Mapper
 *
 * @author shijianpeng
 */
@Mapper
public interface PlcLostContactBatchMapper {

    /**
     * 插入批次記錄
     *
     * @param record 批次記錄
     * @return 影響行數
     */
    int insert(PlcLostContactBatch record);

    /**
     * 根據批次號查詢
     *
     * @param batchNo 批次號
     * @return 批次記錄
     */
    PlcLostContactBatch selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 更新批次狀態
     *
     * @param record 批次記錄
     * @return 影響行數
     */
    int updateByPrimaryKey(PlcLostContactBatch record);
}
