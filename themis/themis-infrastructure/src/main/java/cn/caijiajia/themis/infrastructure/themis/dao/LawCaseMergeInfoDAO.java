package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseMergeInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * The interface Law case merge info dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/16
 */
public interface LawCaseMergeInfoDAO {

    /**
     * 根据批次查询案件合并信息
     *
     * @param batchNo        批次号
     * @param caseStatusList 案件状态
     * @param tagStatus      打标状态
     * @return List<LawCaseMergeInfo> list
     */
    List<LawCaseMergeInfo> selectByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                                    @Param("caseStatusList") List<String> caseStatusList,
                                                                    @Param("tagStatus") String tagStatus);

    /**
     * 根据订单号查询案件合并信息
     *
     * @param orderNo the order no
     * @return LawCaseMergeInfo law case merge info
     */
    LawCaseMergeInfo selectLawCaseInfoMergeByOrderNo(@Param("orderNo") String orderNo);

}
