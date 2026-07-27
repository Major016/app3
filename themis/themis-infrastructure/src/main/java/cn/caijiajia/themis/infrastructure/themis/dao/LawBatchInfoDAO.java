package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.LawBatchInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * The interface Law batch info dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
public interface LawBatchInfoDAO extends LawBatchInfoMapper {
    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<LawBatchInfo> list);

    /**
     * 根据批次号统计
     *
     * @param batchNo 批次号
     * @return int int
     */
    int countByBatchNo(String batchNo);

    /**
     * 根据批次号查询
     *
     * @param batchNo 批次号
     * @return LawBatchInfo law batch info
     */
    LawBatchInfo selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据批次号查询
     *
     * @param batchNo 批次号
     * @return List<LawBatchInfo> list
     */
    List<LawBatchInfo> selectByBatchNoLike(@Param("batchNo") String batchNo);

    /**
     * 查询需要做回收的批次
     *
     * @param batchStatus   批次状态
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片
     * @return List<String> list
     */
    List<String> selectNeedRecycleBatchNo(@Param("batchStatus") String batchStatus,
                                          @Param("shardingTotal") Integer shardingTotal,
                                          @Param("shardingItem") Integer shardingItem);

    /**
     * 查询业务模式
     *
     * @param batchNoList 批次
     * @return List<String> list
     */
    List<String> selectLawSuitModeByBatchNo(@Param("batchNoList") Collection<String> batchNoList);
}
