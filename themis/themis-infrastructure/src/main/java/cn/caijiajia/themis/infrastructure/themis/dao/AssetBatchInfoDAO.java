package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.AssetBatchInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import org.apache.ibatis.annotations.Param;

/**
 * 资产批次信息
 *
 * @author shijianpeng
 */
public interface AssetBatchInfoDAO extends AssetBatchInfoMapper {
    /**
     * 根据批次号统计
     *
     * @param batchNo 批次号
     * @return int
     */
    int countByBatchNo(String batchNo);

    /**
     * 根据批次号查询
     * @param dpBatchNo dp批次号
     * @return AssetBatchInfo
     */
    AssetBatchInfo selectBatchByDpBatchNo(@Param("dpBatchNo") String dpBatchNo);

    /**
     * 根据批次号查询批次信息
     *
     * @param batchNo batchNo
     * @return AssetBatchInfo
     */
    AssetBatchInfo selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据BpmNo查询
     *
     * @param bpmNo bpmNo
     * @return AssetBatchInfo
     */
    AssetBatchInfo selectByBpmNo(@Param("bpmNo") String bpmNo);

    /**
     * 根据批次号查询受让主体
     *
     * @param batchNo 批次号
     * @return String
     */
    String selectAssignedSubjectByBatchNo(@Param("batchNo") String batchNo);
}