package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.accountsettlement.common.request.settleplatform.settlementitem.SettleDimensionInfoReq;
import cn.caijiajia.accountsettlement.common.response.settleplatform.settlementitem.SettleDimensionInfoResp;
import cn.caijiajia.accountsettlement.feignclient.SettlementItemFeignClient;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.domain.enums.StatementAccountStatus;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.vo.SettleAmountVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeFinalStatementInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.StatementAccountDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 描述:事务层
 * @author qiumingli
 */
@Service
@Slf4j
public class TransactionalStatementService {

    @Resource
    private SettlementItemFeignClient settlementItemFeignClient;
    @Resource
    private StatementAccountDAO statementAccountDAO;
    @Resource
    private CheckInfoService checkInfoService;
    @Resource
    private FeeFinalStatementInfoDAO statementInfoDAO;
    @Resource
    private StatementAccountService statementAccountService;

    /**
     * 分组计提
     * @param key 分组规则batchNo，supplierCode,businessItem
     * @param accrualReqList accrualReqList
     */
    @Transactional(rollbackFor = Exception.class)
    public void groupingAccruals(List<String> key, List<AccrualReq> accrualReqList) {
        accrualReqList.forEach(accrualReq -> {
            FeeStatementAccountInfo statementAccountInfo = queryFeeStatementAccountInfo(accrualReq.getStatementAccountCode());
            //保护性判断，如果状态不是待计提，则不允许计提
            if(!StatementAccountStatus.INIT.getCode().equals(statementAccountInfo.getStatus())){
                return;
            }
            statementAccountInfo.setUpdatedBy(ParameterThreadLocal.getName());
            statementAccountInfo.setAccrualAmount(accrualReq.getAccrualAmount());
            statementAccountInfo.setStatus(StatementAccountStatus.ALREADY_ACCRUAL.getCode());
            statementAccountInfo.setStatementUpdatedTime(new Date());
            statementAccountInfo.setUpdatedAt(new Date());
            statementAccountDAO.updateByPrimaryKeySelective(statementAccountInfo);
            // 异步更新账单
            CompletableFuture.runAsync(()->{
                CheckInfoCursorReq infoCursorReq =CheckInfoCursorReq.builder().statementAccountCode(accrualReq.getStatementAccountCode()).build();
                checkInfoService.batchUpdateCheckInfo(infoCursorReq);
            });
        });
        //等这个批次的对账单提交成功后，再调用结算平台接口
        String batchNo = key.get(0);
        String supplierCode = key.get(1);
        String businessItem = key.get(2);
        List<SettleAmountVo> settleAmountVos = statementAccountDAO.getSettleAmountByParam(batchNo, supplierCode, businessItem);
        //只拿第一条
        if (CollectionUtils.isEmpty(settleAmountVos)) {
            log.error("获取金额失败,计提单范围 batchNo:{},supplierCode:{},businessItem:{}", batchNo, supplierCode, businessItem);
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "获取金额失败");
        }
        SettleDimensionInfoReq resp = buildSettleDimensionInfoReq(settleAmountVos.get(0), Constants.STATEMENT_ACCOUNT);

        SettleDimensionInfoResp res = settlementItemFeignClient.settleDimensionInfoReceive(resp);
        log.info("结算平台接口返回参数data:{}", JSONObject.toJSONString(res));
        if (Constants.FAILED.equals(res.getStatus()) && (Constants.STATUS_3.equals(res.getCode()) || Constants.STATUS_4.equals(res.getCode()))) {
            log.error("调用结算平台接口返回失败,计提单范围 batchNo:{},supplierCode:{},businessItem:{}", batchNo, supplierCode, businessItem);
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "调用结算平台接口返回失败");
        }
    }

    /**
     * 构建结算平台请求参数
     *
     * @param settleAmountVo        settleAmountVo
     * @param code code
     * @return SettleDimensionInfoReq
     */
    public SettleDimensionInfoReq buildSettleDimensionInfoReq(SettleAmountVo settleAmountVo, String code) {
        SettleDimensionInfoReq resp = new SettleDimensionInfoReq();
        resp.setBatchNo(settleAmountVo.getBatchNo());
        resp.setDimensionType(Constants.DIMENSION_TYPE);
        resp.setDimensionCode(settleAmountVo.getSupplierCode());
        resp.setBalanceComponent(Constants.SETTLE_AMOUNT);
        resp.setFeeCode(settleAmountVo.getBusinessItem());
        resp.setBizDate(settleAmountVo.getBatchNo());
        resp.setRunTime(new Date());
        resp.setSettleAmountA(settleAmountVo.getAccrualAmount());
        //如果有结算金额，则结算金额就是结算金额
        if(code.equals(Constants.FINAL_STATEMENT_ACCOUNT)){
            resp.setSettleAmountA(settleAmountVo.getSettleAmount());
            resp.setSettleAmountB(settleAmountVo.getSettleAmount());
        } else {
            resp.setSettleAmountA(settleAmountVo.getAccrualAmount());
            resp.setSettleAmountB(settleAmountVo.getAccrualAmount());
        }
        return resp;
    }

    /**
     * 根据结算单号查询结算单
     * @param statementAccountCode 结算单号
     * @return FeeStatementAccountInfo
     */
    public FeeStatementAccountInfo queryFeeStatementAccountInfo(String statementAccountCode){
        FeeStatementAccountInfoExample example =new FeeStatementAccountInfoExample();
        example.createCriteria().andStatementAccountCodeEqualTo(statementAccountCode);
        List<FeeStatementAccountInfo> statementAccountInfos = statementAccountDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(statementAccountInfos)){
            return statementAccountInfos.get(0);
        }
        return null;
    }

    /**
     * 分组结算
     * @param key 分组规则batchNo，supplierCode,businessItem
     * @param accountReqs accountReqs
     */
    @Transactional(rollbackFor = Exception.class)
    public void groupingStatementInfos(List<String> key, List<SettleAccountReq> accountReqs) {
        accountReqs.forEach(accountReq -> {
            //提交结算
            FeeFinalStatementInfoExample example=new FeeFinalStatementInfoExample();
            example.createCriteria().andSettleAccountCodeEqualTo(accountReq.getSettleAccountCode());
            List<FeeFinalStatementInfo> finalStatementInfos = statementInfoDAO.selectByExample(example);
            
            if(CollectionUtils.isNotEmpty(finalStatementInfos)){
                FeeFinalStatementInfo feeFinalStatementInfo = finalStatementInfos.get(0);
                //保护性代码 结算单状态不是待结算，跳过
                if(!Integer.valueOf(1).equals(feeFinalStatementInfo.getStatus())){
                    return;
                }

                FinalStatementInfoAddReq req = buildFinalStatementInfoAddReq(accountReq.getSettleAccountCode());
                FeeFinalStatementInfo finalStatementInfo =new FeeFinalStatementInfo();

                finalStatementInfo.setId(feeFinalStatementInfo.getId());
                finalStatementInfo.setSettleAccountCode(req.getSettleAccountCode());
                finalStatementInfo.setUpdatedAt(new Date());
                finalStatementInfo.setStatus(Constants.TWO);
                finalStatementInfo.setUpdatedBy(ParameterThreadLocal.getName());
                finalStatementInfo.setCreatedBy(ParameterThreadLocal.getName());
                finalStatementInfo.setStatementTime(new Date());
                statementInfoDAO.updateByPrimaryKeySelective(finalStatementInfo);

                //更新对账单信息
                if(CollectionUtils.isNotEmpty(req.getFinalStatementBasicInfo().getStatementAccountCodes())){
                    FeeStatementAccountInfoExample feeStatementAccountInfoExample =new FeeStatementAccountInfoExample();
                    feeStatementAccountInfoExample.createCriteria().andStatementAccountCodeIn(req.getFinalStatementBasicInfo().getStatementAccountCodes());
                    List<FeeStatementAccountInfo> statementAccountInfos = statementAccountDAO.selectByExample(feeStatementAccountInfoExample);
                    statementAccountInfos.forEach(info->{
                        info.setUpdatedAt(new Date());
                        info.setSettleAccountCode(finalStatementInfo.getSettleAccountCode());
                        info.setStatementUpdatedTime(new Date());
                        if("2".equals(req.getType())){
                            info.setStatus(StatementAccountStatus.SETTLEMENT.getCode());
                        }
                        statementAccountDAO.updateByPrimaryKey(info);
                    });
                }
            }
        });
        //等这个批次的结算单提交成功后，再调用结算平台接口
        String batchNo = key.get(0);
        String supplierCode = key.get(1);
        String businessItem = key.get(2);
        List<SettleAmountVo> settleAmountVos = statementAccountDAO.getSettleAmountByParam(batchNo, supplierCode, businessItem);
        //只拿第一条
        if(CollectionUtils.isEmpty(settleAmountVos)){
            log.error("获取金额失败,结算单范围 batchNo:{},supplierCode:{},businessItem:{}", batchNo, supplierCode, businessItem);
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "获取金额失败");
        }
        SettleDimensionInfoReq resp = buildSettleDimensionInfoReq(settleAmountVos.get(0), Constants.FINAL_STATEMENT_ACCOUNT);
        SettleDimensionInfoResp res = settlementItemFeignClient.settleDimensionInfoReceive(resp);
        log.info("结算平台接口返回参数data:{}", JSONObject.toJSONString(res));
        if (Constants.FAILED.equals(res.getStatus()) && (Constants.STATUS_3.equals(res.getCode()) || Constants.STATUS_4.equals(res.getCode()))) {
            log.error("调用结算平台接口返回失败,计提单范围 batchNo:{},supplierCode:{},businessItem:{}", batchNo, supplierCode, businessItem);
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "调用结算平台接口返回失败");
        }
    }

    /**
     * 构建结算单
     * @param settleAccountCode 结算单号
     * @return FinalStatementInfoAddReq
     */
    private FinalStatementInfoAddReq buildFinalStatementInfoAddReq(String settleAccountCode){
        FinalStatementInfoAddReq req = new FinalStatementInfoAddReq();
        FinalStatementInfoAddReq.FinalStatementBasicInfo basicInfo = new FinalStatementInfoAddReq.FinalStatementBasicInfo();
        req.setType(String.valueOf(Constants.TWO));
        req.setSettleAccountCode(settleAccountCode);
        List<FeeStatementAccountInfo> statementAccountByFinalStatementCode = statementAccountService.getStatementAccountByFinalStatementCode(settleAccountCode);
        List<String> accountCodes = statementAccountByFinalStatementCode.stream().map(FeeStatementAccountInfo::getStatementAccountCode).collect(Collectors.toList());
        basicInfo.setStatementAccountCodes(accountCodes);
        req.setFinalStatementBasicInfo(basicInfo);
        return req;
    }

    /**
     * 新增或者修改
     *
     * @param req     req
     * @param oldInfo oldInfo
     * @param name
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void addOrUpdateStatementAccount(StatementAccountAddReq req, FeeStatementAccountInfo oldInfo, String name){
        FeeStatementAccountInfo statementAccount;
        if(oldInfo == null){
            statementAccount =new FeeStatementAccountInfo();
            statementAccountService.buildStatementAccount("0",statementAccount,req, name);
        }else {
            statementAccount = oldInfo;
        }
        Date cycleBeginTime = DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime());
        Date cycleEndTime = DateUtils.getTimeAtEndOfDay(req.getCycleEndTime());
        BigDecimal statementAmount = BigDecimal.ZERO;
        Long id = 0L;
        int size = 1000;
        List<FeeCheckInfo> feeCheckInfos = null;
        while (size == 1000){
            feeCheckInfos = checkInfoService.selectInfoByCodeAndTime(req.getFeeCode(), cycleBeginTime, cycleEndTime, id, 1000);

            if (CollectionUtils.isEmpty(feeCheckInfos)) break;

            size = feeCheckInfos.size();
            if(CollectionUtils.isNotEmpty(feeCheckInfos)){
                //因为是正序所以取最后一个字段的id
                id = feeCheckInfos.get(size-1).getId();
                statementAmount = statementAmount.add(statementAccountService.updateStatementAmount(feeCheckInfos));
                checkInfoService.batchUpdateCheckInfoByStatementAccount(feeCheckInfos,statementAccount.getStatementAccountCode());
            }
        }
        DecimalFormat decimalFormat = new DecimalFormat("0.00#");
        if(oldInfo != null){
            statementAccountService.updateStatementAccount(decimalFormat.format(statementAmount), statementAccount, req, name);
            statementAccountDAO.updateByPrimaryKeySelective(oldInfo);
        }else {
            statementAccount.setStatementAmount(decimalFormat.format(statementAmount));
            statementAccountDAO.insertSelective(statementAccount);
        }
    }
}
