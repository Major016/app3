package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.domain.asset.AssetDebtContractBO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseMergeInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AssetCaseMergeInfoDAO
 *
 * @author shijianpeng
 */
public interface AssetCaseMergeInfoDAO {

    /**
     * 根据批次查询案件Uid
     *
     * @param batchNo    批次号
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @return List<String>
     */
    List<String> selectUidByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                             @Param("caseStatus") String caseStatus,
                                                             @Param("tagStatus") String tagStatus);

    /**
     * 根据批次查询案件合并信息
     *
     * @param batchNo    批次号
     * @param uidList    uid
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @return List<AssetCaseMergeInfo>
     */
    List<AssetCaseMergeInfo> selectByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                                      @Param("uidList") List<String> uidList,
                                                                      @Param("caseStatus") String caseStatus,
                                                                      @Param("tagStatus") String tagStatus);

    /**
     * 根据Id查询
     *
     * @param idList id
     * @return List<AssetDebtContractBO>
     */
    List<AssetDebtContractBO> selectDebtCaseById(@Param("idList") List<Long> idList);

    /**
     * 根据订单号查询
     * @param orderNo orderNo
     * @return AssetCaseMergeInfo
     */
    AssetCaseMergeInfo selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询基本信息
     * @param orderNo orderNo
     * @return AssetCaseMergeInfo
     */
    AssetCaseMergeInfo selectBaseByOrderNo(@Param("orderNo") String orderNo);
}
