package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.LawCaseProgressInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseProgressInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * The interface Law case progress info dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
public interface LawCaseProgressInfoDAO extends LawCaseProgressInfoMapper {

    /**
     * 根据批次号和订单号查询最新创建的一条进展
     *
     * @param batchNo the batch no
     * @param orderNo the order no
     * @return list law case progress info
     */
    LawCaseProgressInfo selectLatestCreateByBatchNoAndOrderNo(@Param("batchNo") String batchNo, @Param("orderNo") String orderNo);

    /**
     * 根据订单号查询最新创建的进展
     *
     * @param orderNo the order no
     * @return list law case progress info
     */
    LawCaseProgressInfo selectLatestCreateByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询最新创建的进展
     *
     * @param orderNo           the order no
     * @param excludeProgressId the exclude progress id
     * @return list law case progress info
     */
    LawCaseProgressInfo selectLatestCreateWithExcludeProgressIdByOrderNo(@Param("orderNo") String orderNo,@Param("excludeProgressId") Long excludeProgressId);

    /**
     * 根据订单号获取
     *
     * @param orderNo the order no
     * @return List<LawCaseProgressInfo> list
     */
    List<LawCaseProgressInfo> selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * Batch insert selective.
     *
     * @param partitionList the partition list
     */
    void batchInsertSelective(@Param("list") List<LawCaseProgressInfo> partitionList);
}
