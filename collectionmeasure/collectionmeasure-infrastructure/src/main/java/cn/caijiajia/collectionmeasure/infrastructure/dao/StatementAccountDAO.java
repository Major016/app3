package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.dto.req.StatementAccountPageReq;
import cn.caijiajia.collectionmeasure.dto.req.StatementAccountSumReq;
import cn.caijiajia.collectionmeasure.dto.resp.StatementAccountPageResp;
import cn.caijiajia.collectionmeasure.dto.vo.SettleAmountVo;
import cn.caijiajia.collectionmeasure.dto.vo.StatementAccountSumVo;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.FeeStatementAccountInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeStatementAccountInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author wangdayong
 */
public interface StatementAccountDAO extends FeeStatementAccountInfoMapper{

    List<StatementAccountPageResp> page(StatementAccountPageReq req);

    StatementAccountPageResp selectAccountInfoBySettleAccountCode(@Param("settleAccountCode") String settleAccountCode);

    /**
     * 根据费用编码和结算批次号查询结算账户信息
     * @param feeCode 费用编码
     * @param batchNo 结算批次号
     * @return FeeStatementAccountInfo
     */
    FeeStatementAccountInfo selectAccountInfoByFeeCodeAndBatchNo(@Param("feeCode") String feeCode, @Param("batchNo") String batchNo);

    /**
     * 根据结算批次号、供应商编码、业务项目查询结算账户信息
     * @param batchNo 结算批次号
     * @param supplierCode 供应商编码
     * @param businessItem 业务项目
     * @param status 状态
     * @return 结算账户信息
     */
    List<FeeStatementAccountInfo> selectListByBatchNoAndSNameAndBItem(@Param("batchNo") String batchNo,
                                                                      @Param("supplierCode") String supplierCode,
                                                                      @Param("businessItem") String businessItem,
                                                                      @Param("status") Integer status);

    /**
     * 根据结算批次号、供应商编码、业务项目查询结算金额
     * @param batchNo 结算批次号
     * @param supplierCode 供应商编码
     * @param businessItem 业务项目
     * @return 结算金额
     */
    List<SettleAmountVo> getSettleAmountByParam(@Param("batchNo") String batchNo,
                                                @Param("supplierCode") String supplierCode,
                                                @Param("businessItem") String businessItem);

    /**
     * 统计对账单金额
     * @param req StatementAccountPageReq
     * @return StatementAccountSumResp
     */
    StatementAccountSumVo sum(StatementAccountSumReq req);

    /**
     * 根据对账单编号查询结算账户信息
     * @param statementAccountCode statementAccountCode
     * @return StatementAccountPageResp
     */
    StatementAccountPageResp selectAccountInfoByStatementAccountCode(@Param("statementAccountCode") String statementAccountCode);

    /**
     * 根据供应商类型和批次分组得到List
     * @param codeList codeList
     * @return List<StatementAccountPageResp>
     */
    List<StatementAccountPageResp> selectListGroupByBatchNoAndSupplierType(@Param("codeList")List<String> codeList);

    /**
     * 根据状态和日期分组得到List
     * @param shardingTotal shardingTotal
     * @param shardingItem shardingItem
     * @param statementGenerateTime statementGenerateTime
     * @return List<FeeStatementAccountInfo>
     */
    List<FeeStatementAccountInfo> shardingInfoByStatusAndTime(@Param("shardingTotal")Integer shardingTotal, @Param("shardingItem")Integer shardingItem, @Param("statementGenerateTime")Date statementGenerateTime);

    /**
     * 分页查询对账单信息并且额外再查询结算单下的对账单
     * @param req StatementAccountPageReq
     * @return List<StatementAccountPageResp>
     */
    List<StatementAccountPageResp> pageAddSettleAccountCode(StatementAccountPageReq req);
}
