package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.FinalStatementPageReq;
import cn.caijiajia.collectionmeasure.dto.req.FinalStatementSumReq;
import cn.caijiajia.collectionmeasure.dto.resp.FinalStatementInfoSumResp;
import cn.caijiajia.collectionmeasure.dto.resp.FinalStatementPageResp;
import cn.caijiajia.collectionmeasure.dto.vo.FinalStatementInfoSumVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.FeeFinalStatementInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeFinalStatementInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeStatementAccountInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FeeFinalStatementInfoDAO extends FeeFinalStatementInfoMapper {

    List<FinalStatementPageResp> page(FinalStatementPageReq req);

    FinalStatementPageResp selectStatementInfoBySettleAccountCode(@Param("settleAccountCode") String settleAccountCode);

    /**
     * 根据对账单编号、供应商编码、业务事项查询结算单信息
     * @param batchNo       对账单编号
     * @param supplierCode  供应商编码
     * @param businessItem  业务事项
     * @param status        状态
     * @return List<FeeFinalStatementInfo>
     */
    List<FeeFinalStatementInfo> selectFinalStatementListByBatchNoAndSCodeAndBItem(@Param("batchNo") String batchNo,
                                                                                  @Param("supplierCode") String supplierCode,
                                                                                  @Param("businessItem") String businessItem,
                                                                                  @Param("status") int status);

    /**
     * 结算单页面汇总金额
     * @param req FinalStatementPageReq
     * @return FinalStatementInfoSumResp
     */
    FinalStatementInfoSumVo sum(FinalStatementSumReq req);

    /**
     * 根据对账单编号查询结算单信息
     * @param settleAccountCode 对账单编号
     * @return FeeFinalStatementInfo
     */
    String selectStatementAccountCodeBySettleAccountCode(@Param("settleAccountCode") String settleAccountCode);
}
