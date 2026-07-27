package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.collectionmeasure.application.bo.BpmProcessKeyBo;
import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.fees.StatementAccountConverter;
import cn.caijiajia.collectionmeasure.application.job.fees.FeeCheckInfoCommonService;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.JsonUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.dto.vo.StatementAccountInfoBpmVo;
import cn.caijiajia.collectionmeasure.dto.vo.StatementAccountSumVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BpmLogInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.CheckInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeAttachmentsInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.StatementAccountDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author wangdayong
 */
@Service
@Slf4j
public class StatementAccountService {

    @Resource
    private StatementAccountDAO statementAccountDAO;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private CheckInfoDAO checkInfoDAO;
    @Resource
    private FeeAttachmentsInfoDAO attachmentsInfoDAO;
    @Resource
    private Configs configs;
    @Resource
    private FlowplusFeignDelegator flowplusFeignDelegator;
    @Resource
    private BpmLogInfoService bpmLogInfoService;
    @Resource
    private StatementAccountConverter accountConverter;
    @Resource
    private BpmLogInfoDAO bpmLogInfoDAO;
    @Resource
    private SupplierService supplierService;
    @Value("${collectionmeasure.download.domain}")
    private String domain;
    @Resource
    private CheckInfoService checkInfoService;
    @Resource
    private FeeTypeService feeTypeService;
    @Resource
    private TransactionalStatementService transactionalStatementService;
    @Resource
    private FeeCheckInfoCommonService feeCheckInfoCommonService;
    @Resource
    private OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;
    @Autowired
    private ApplicationContext context;



    /**
     * 新增或者修改
     *
     * @param req  StatementAccountAddReq
     * @param name
     */
    public void runAsyncAddAndUpdate(StatementAccountAddReq req, String name){
        distributedLock.lock(RedisLockKey.FEE_STATEMENT_ACCOUNT_ADD.getCode() + req.getFeeCode());
        try {
            //新增逻辑，先根据batchNo和feeCode看看有没有对账单，
            FeeStatementAccountInfo oldInfo = statementAccountDAO.selectAccountInfoByFeeCodeAndBatchNo(req.getFeeCode(), req.getBatchNo());
            FeeTypeInfo feeTypeInfo = feeTypeService.queryFeeTypeByFeeCode(req.getFeeCode());
            if(oldInfo == null){
                FeeStatementAccountInfo statementAccount =new FeeStatementAccountInfo();
                //单价制需要看对账单是否之前作废过，如果最新的一条为作废，要重新计算账单明细金额
                if(BillingModeEnum.PRICE.getCode().equals(feeTypeInfo.getBillingMode()) && checkDataIsCancel(req.getFeeCode(), req.getBatchNo())){
                    transactionalStatementService.addOrUpdateStatementAccount(req, null, name);
                } else {
                    String statementAmount = getStatementAmount(req);
                    buildStatementAccount(statementAmount,statementAccount,req, name);
                    statementAccountDAO.insertSelective(statementAccount);
                    Date cycleBeginTime = DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime());
                    Date cycleEndTime = DateUtils.getTimeAtEndOfDay(req.getCycleEndTime());
                    CheckInfoCursorReq infoCursorReq =CheckInfoCursorReq.builder().feeCode(req.getFeeCode()).cycleBeginTime(cycleBeginTime).cycleEndTime(cycleEndTime).build();
                    checkInfoService.batchUpdateCheckInfoByAdd(infoCursorReq,statementAccount.getStatementAccountCode());
                }
            } else if(StatementAccountStatus.INIT.getCode().equals(oldInfo.getStatus())){
                    if(BillingModeEnum.PRICE.getCode().equals(feeTypeInfo.getBillingMode())){
                        //可更新
                        transactionalStatementService.addOrUpdateStatementAccount(req, oldInfo, name);
                    } else {
                        //可更新
                        String statementAmount = getStatementAmount(req);
                        updateStatementAccount(statementAmount, oldInfo, req, name);
                        statementAccountDAO.updateByPrimaryKeySelective(oldInfo);
                        Date cycleBeginTime = DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime());
                        Date cycleEndTime = DateUtils.getTimeAtEndOfDay(req.getCycleEndTime());
                        CheckInfoCursorReq infoCursorReq =CheckInfoCursorReq.builder().feeCode(req.getFeeCode()).cycleBeginTime(cycleBeginTime).cycleEndTime(cycleEndTime).build();
                        checkInfoService.batchUpdateCheckInfoByAdd(infoCursorReq,oldInfo.getStatementAccountCode());
                    }
            } else {
                log.warn("更新对账单异常,该对账单已不是初始化状态 code:" + oldInfo.getStatementAccountCode());
            }
         }catch (CjjClientException e){
            throw e;
        }catch (Exception e){
             log.warn("新增对账单异常",e);
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "新增对账单异常");
         } finally {
            distributedLock.unlock(RedisLockKey.FEE_STATEMENT_ACCOUNT_ADD.getCode()+req.getFeeCode());
        }
    }

    /**
     * 新增或者修改
     * @param req StatementAccountAddReq
     */
    public void addOrUpdate(StatementAccountAddReq req){
        if(req.getCheck()){
            //需要校验
            //新增逻辑，先根据batchNo和feeCode看看有没有对账单
            FeeStatementAccountInfo oldInfo = statementAccountDAO.selectAccountInfoByFeeCodeAndBatchNo(req.getFeeCode(), req.getBatchNo());
            if(oldInfo != null){
                if(StatementAccountStatus.INIT.getCode().equals(oldInfo.getStatus())){
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "对账单已生成，是否需要重新生成？");
                } else {
                    throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "对账单已生成，并已计提，请勿重复生成");
                }
            }
        }
        String name = ParameterThreadLocal.getName();
        CompletableFuture.runAsync(()->{
            runAsyncAddAndUpdate(req, name);
        });
    }


    /**
     * 校验对账单最新的一条是否为作废
     * @param feeCode feeCode
     * @param batchNo batchNo
     * @return
     */
    private boolean checkDataIsCancel(String feeCode, String batchNo){
        FeeStatementAccountInfoExample example = new FeeStatementAccountInfoExample();
        FeeStatementAccountInfoExample.Criteria criteria = example.createCriteria();
        criteria.andFeeCodeEqualTo(feeCode).andBatchNoEqualTo(batchNo);
        example.setOrderByClause("updated_at desc");
        List<FeeStatementAccountInfo> feeStatementAccountInfos = statementAccountDAO.selectByExample(example);
        if(CollectionUtils.isEmpty(feeStatementAccountInfos)){
            return false;
        }
        return StatementAccountStatus.CANCEL.getCode().compareTo(feeStatementAccountInfos.get(0).getStatus()) == 0;
    }

    /**
     * 构建更新对账单
     * @param statementAmount statementAmount
     * @param oldInfo FeeStatementAccountInfo
     * @param req StatementAccountAddReq
     */
    public void updateStatementAccount(String statementAmount, FeeStatementAccountInfo oldInfo, StatementAccountAddReq req, String name) {
        oldInfo.setStatementAmount(statementAmount);
        oldInfo.setCycleBeginTime(DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime()));
        oldInfo.setCycleEndTime(DateUtils.getTimeAtEndOfDay(req.getCycleEndTime()));
        oldInfo.setUpdatedAt(new Date());
        oldInfo.setStatementUpdatedTime(new Date());
        oldInfo.setUpdatedBy(name);
    }

    /**
     * 构建新增对账单
     *
     * @param statementAmount  statementAmount
     * @param statementAccount FeeStatementAccountInfo
     * @param req              StatementAccountAddReq
     * @param name             name
     */
    public void buildStatementAccount(String statementAmount, FeeStatementAccountInfo statementAccount, StatementAccountAddReq req, String name){
        statementAccount.setStatementAmount(statementAmount);
        statementAccount.setStatementAccountCode(this.getStatementAccountCode());
        statementAccount.setBatchNo(req.getBatchNo());
        statementAccount.setFeeCode(req.getFeeCode());
        statementAccount.setCycleBeginTime(DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime()));
        statementAccount.setCycleEndTime(DateUtils.getTimeAtEndOfDay(req.getCycleEndTime()));
        statementAccount.setStatementGenerateTime(new Date());
        statementAccount.setCreatedAt(new Date());
        statementAccount.setUpdatedAt(new Date());
        statementAccount.setStatus(StatementAccountStatus.INIT.getCode());
        statementAccount.setStatementUpdatedTime(new Date());
        statementAccount.setCreatedBy(name);
        statementAccount.setUpdatedBy(name);

        //新字段关联业务事项根据feeCode换取 如果关联业务事项得不到如何处理
        FeeTypeInfo feeTypeInfo = feeTypeService.queryFeeTypeByFeeCode(req.getFeeCode());
        if(feeTypeInfo != null){
            statementAccount.setBusinessItem(feeTypeInfo.getBusinessItem());
        }
    }


    /**
     * 根据feeCode和周期查询对账单
     * @param req StatementAccountAddReq
     * @return List<FeeCheckInfo>
     */
    public List<FeeCheckInfo> queryCheckInfos(StatementAccountAddReq req){
        FeeCheckInfoExample example =new FeeCheckInfoExample();
        Date cycleBeginTime = DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime());
        Date cycleEndTime = DateUtils.getTimeAtEndOfDay(req.getCycleEndTime());
        example.createCriteria().andFeeCodeEqualTo(req.getFeeCode()).andBusinessTimeGreaterThanOrEqualTo(cycleBeginTime)
                .andBusinessTimeLessThanOrEqualTo(cycleEndTime)
                .andStatusNotEqualTo(FeeCheckInfoStatus.CANCEL.getCode());
        return checkInfoDAO.selectByExample(example);
    }

    /**
     * 获取对账单金额
     * @param req StatementAccountAddReq
     * @return String
     */
    public String getStatementAmount(StatementAccountAddReq req){
        List<FeeCheckInfo> feeCheckInfos = queryCheckInfos(req);
        if(CollectionUtils.isNotEmpty(feeCheckInfos)){
            BigDecimal bigDecimal =BigDecimal.ZERO;
            BigDecimal bigDecimals = feeCheckInfos.parallelStream().map(s ->new BigDecimal(s.getCheckAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            bigDecimal=bigDecimal.add(bigDecimals);
            DecimalFormat decimalFormat = new DecimalFormat("0.00#");
            return decimalFormat.format(bigDecimal);
        }
        return "0";
    }

    /**
     * 更新对账单金额
     * @param feeCheckInfos feeCheckInfos
     * @return String
     */
    public BigDecimal updateStatementAmount(List<FeeCheckInfo> feeCheckInfos){
        if(CollectionUtils.isNotEmpty(feeCheckInfos)){
            //要重新计算账单明细金额,单价重新获取
            BigDecimal bigDecimal =BigDecimal.ZERO;
            feeCheckInfos.parallelStream().forEach(info ->{
                String price = feeCheckInfoCommonService.getPrice(info.getFeeCode(), info.getBusinessTime());
                if(StringUtils.isNotEmpty(price)){
                    //先判断是否单价金额是否一致，一致就不用再重新计算
                    if(info.getPrice().equals(price)){
                        return;
                    }
                    info.setPrice(price);
                    //然后重新计算金额
                    BigDecimal multiply = new BigDecimal(info.getPrice()).multiply(new BigDecimal(info.getChargingNum()));
                    if(StringUtils.isNotEmpty(info.getExtraFee())){
                        multiply = multiply.add(new BigDecimal(info.getExtraFee()));
                    }
                    info.setCheckAmount(multiply.toString());
                }
            });
            BigDecimal bigDecimals = feeCheckInfos.parallelStream().map(s ->new BigDecimal(s.getCheckAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            bigDecimal=bigDecimal.add(bigDecimals);
            return bigDecimal;
        }
        return BigDecimal.ZERO;
    }


    /**
     * 分页查询对账单
     * @param req StatementAccountPageReq
     * @return PageResponse<StatementAccountPageResp>
     */
    public PageResponse<StatementAccountPageResp> page(StatementAccountPageReq req){
        Page<StatementAccountPageResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        if(req.getCycleBeginTime()!=null){
            req.setCycleBeginTime(DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime()));
        }
        if(req.getCycleEndTime()!=null){
            req.setCycleEndTime(DateUtils.getTimeAtEndOfDay(req.getCycleEndTime()));
        }
        CompletableFuture<StatementAccountSumResp> future = CompletableFuture.supplyAsync(() -> sum(req));
        List<StatementAccountPageResp> res=statementAccountDAO.page(req);
        buildstatementAccountByBusinessItem(res);
        StatementAccountSumResp join = future.join();
        return PageResponse.of(page.getTotal(), page.getPages(), res, join);
    }

    /**
     * 根据业务事项code查询业务事项名称
     * @param res List<StatementAccountPageResp>
     */
    private void buildstatementAccountByBusinessItem(List<StatementAccountPageResp> res){
        Set<String> hashSet = new HashSet<>();
        res.forEach(data -> {
            hashSet.add(data.getBusinessItem());
        });
        if(!CollectionUtils.isEmpty(hashSet)){
            HashMap<String, String> business = new HashMap<>();
            hashSet.forEach(businessCode -> {
                String name = feeTypeService.getBusinessItemNameByBusinessItemCode(businessCode);
                business.put(businessCode, name);
            });
            res.forEach(data -> {
                data.setBusinessItemName(business.get(data.getBusinessItem()));
                data.setSupplierTypeName(SupplierTypeEnum.getDesc(data.getSupplierType()).getDesc());
            });
        }
    }

    /**
     * 根据对账单编号查询对账单信息
     * @param statementAccountCode 对账单编号
     * @return StatementAccountPageResp
     */
    public StatementAccountInfoResp getStatementAccount(String statementAccountCode){
         StatementAccountPageReq req =new StatementAccountPageReq();
         req.setStatementAccountCode(statementAccountCode);
         req.setPageNum(1);
         req.setPageSize(1);
         StatementAccountInfoResp resp =new StatementAccountInfoResp();
         List<StatementAccountPageResp> statementAccountInfos = statementAccountDAO.page(req);
         if(CollectionUtils.isNotEmpty(statementAccountInfos)){
             StatementAccountPageResp feeStatementAccountInfo = statementAccountInfos.get(0);
             resp=accountConverter.toStatementAccountInfoResp(feeStatementAccountInfo);

             FeeAttachmentsInfoExample infoExample =new FeeAttachmentsInfoExample();
             infoExample.createCriteria().andBusinessCodeEqualTo(resp.getStatementAccountCode())
                     .andTypeEqualTo(String.valueOf(Constants.TWO));
             List<FeeAttachmentsInfo> feeAttachmentsInfos = attachmentsInfoDAO.selectByExample(infoExample);
             if(CollectionUtils.isNotEmpty(feeAttachmentsInfos)){
                 List<StatementAccountInfoResp.AttachmentsInfo> attachmentsInfoList = feeAttachmentsInfos.stream().map(info -> StatementAccountInfoResp.AttachmentsInfo.builder().fileName(info.getFileName()).ossUrl(info.getOssUrl()).build()).collect(Collectors.toList());
                 resp.setAttachmentsInfoList(attachmentsInfoList);
             }
             resp.setSupplierTypeName(SupplierTypeEnum.getDesc(resp.getSupplierType()).getDesc());
         }
         return resp;
    }

    /**
     * 计提
     * @param req req
     */
    public void accrual(AccrualReq req){
        String accrualAmount = req.getAccrualAmount();
        if(accrualAmount.contains(Constants.POINT)){
            String amountSub = accrualAmount.substring(accrualAmount.indexOf(Constants.POINT) + 1);
            if(amountSub.length() > 2){
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "单价不能大于两位小数");
            }
        }
        FeeStatementAccountInfo statementAccountInfo = queryFeeStatementAccountInfo(req.getStatementAccountCode());
        List<Integer> statusList = Stream.of(StatementAccountStatus.values()).map(StatementAccountStatus::getCode).filter(info->!info.equals(StatementAccountStatus.INIT.getCode())).collect(Collectors.toList());
        if(Objects.isNull(statementAccountInfo) || statusList.contains(statementAccountInfo.getStatus())){
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "对账单不能重复计提");
        }
        statementAccountInfo.setUpdatedBy(ParameterThreadLocal.getName());
        statementAccountInfo.setAccrualAmount(req.getAccrualAmount());
        statementAccountInfo.setStatus(StatementAccountStatus.ALREADY_ACCRUAL.getCode());
        statementAccountInfo.setStatementUpdatedTime(new Date());
        statementAccountInfo.setUpdatedAt(new Date());
        statementAccountDAO.updateByPrimaryKeySelective(statementAccountInfo);
        // 异步更新账单
        CompletableFuture.runAsync(()->{
            CheckInfoCursorReq infoCursorReq =CheckInfoCursorReq.builder().statementAccountCode(req.getStatementAccountCode()).build();
            checkInfoService.batchUpdateCheckInfo(infoCursorReq);
        });
    }

    /**
     * 查询对账单信息
     * @param statementAccountCode 对账单单号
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
     * 对账单对账详情
     * @param statementAccountCode 对账单单号
     * @return ReconciliationDetailResp
     */
    public ReconciliationDetailResp reconciliationDetail(String statementAccountCode){
        StatementAccountPageReq req =new StatementAccountPageReq();
        req.setStatementAccountCode(statementAccountCode);
        req.setPageNum(1);
        req.setPageSize(1);
        ReconciliationDetailResp resp =new ReconciliationDetailResp();
        List<StatementAccountPageResp> statementAccountInfos = statementAccountDAO.page(req);
        if(CollectionUtils.isNotEmpty(statementAccountInfos)){
            resp=accountConverter.toReconciliationDetailResp(statementAccountInfos.get(0));
            buildBpmInfoAndAttachments(resp);
            calculateDifferenceRate(resp);

        }
        return resp;
    }

    /**
     * 差异率计算
     * @param resp ReconciliationDetailResp
     */
    private void calculateDifferenceRate(ReconciliationDetailResp resp){
        BigDecimal statementAmount = BigDecimalUtil.getBigDecimal(resp.getStatementAmount());
        BigDecimal supplierStatementAmount = BigDecimalUtil.getBigDecimal(resp.getSupplierStatementAmount());
        //保护性代码，如果上面字段为空或者为0，则不进行计算
        if(supplierStatementAmount.compareTo(BigDecimalUtil.ZERO) == 0
                || statementAmount.compareTo(BigDecimalUtil.ZERO) == 0){
            resp.setDifferenceRate("-");
        }
        //计算差异率
        BigDecimal result = supplierStatementAmount.subtract(statementAmount).divide(statementAmount, 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        result = BigDecimalUtil.formatAmount(result, 2, RoundingMode.HALF_UP);
        BigDecimal abs = result.abs();
        resp.setHighLight(abs.compareTo(new BigDecimal(configs.getHighLightConfig())) >= 0);
        resp.setDifferenceRate(result + Constants.LIKE);
    }

    /**
     * 构建BpmInfo和附件信息
     * @param resp ReconciliationDetailResp
     */
    private void buildBpmInfoAndAttachments(ReconciliationDetailResp resp){
        BpmLogInfoExample example =new BpmLogInfoExample();
        example.setOrderByClause("commit_time desc");
        example.createCriteria().andBusinessCodeEqualTo(resp.getStatementAccountCode());
        List<BpmLogInfo> bpmLogInfos = bpmLogInfoDAO.selectByExample(example);
        if(CollectionUtils.isNotEmpty(bpmLogInfos)){
            List<ReconciliationDetailResp.BpmInfo> bpmInfoList = bpmLogInfos.stream().map(info -> {
                ReconciliationDetailResp.BpmInfo bpmInfo = ReconciliationDetailResp.BpmInfo.builder().bpmCode(info.getBpmCode())
                        .status(BpmStatus.valueOf(info.getStatus()).getDesc())
                        .remark(info.getRemark())
                        .commitTime(info.getCommitTime())
                        .bpmId(info.getBpmId()).build();
                HashMap<String, String> param = new HashMap<>();
                param.put("processInstId",bpmInfo.getBpmId());
                param.put("uid", ParameterThreadLocal.getUid());
                log.info("oaplusAwsbpmFeignClient.getString param:{}", param);
                String resString = null;
                try {
                    resString = oaplusAwsbpmFeignClient.getString(Constants.BPM_COMMAND, param);
                } catch (Exception e) {
                    log.warn("oaplusAwsbpmFeignClient.getString is error.", e);
                    return bpmInfo;
                }
                if(StringUtils.isEmpty(resString)){
                    log.info("oaplusAwsbpmFeignClient.getString res is null. param:{}", param);
                    return bpmInfo;
                }
                BpmUrlResp bpmUrlResp = JsonUtil.readValue(resString, BpmUrlResp.class);
                if(bpmUrlResp != null){
                    bpmInfo.setUrl(bpmUrlResp.getUrl());
                }
                return bpmInfo;
            }).collect(Collectors.toList());
            resp.setBpmInfos(bpmInfoList);
        }
        FeeAttachmentsInfoExample infoExample =new FeeAttachmentsInfoExample();
        infoExample.createCriteria().andBusinessCodeEqualTo(resp.getStatementAccountCode())
                .andTypeEqualTo(String.valueOf(Constants.TWO));
        List<FeeAttachmentsInfo> feeAttachmentsInfos = attachmentsInfoDAO.selectByExample(infoExample);
        if(CollectionUtils.isNotEmpty(feeAttachmentsInfos)){
            List<ReconciliationDetailResp.AttachmentsInfo> attachmentsInfoList = feeAttachmentsInfos.stream().map(info -> ReconciliationDetailResp.AttachmentsInfo.builder().fileName(info.getFileName()).ossUrl(info.getOssUrl()).build()).collect(Collectors.toList());
            resp.setAttachmentsInfos(attachmentsInfoList);
        }
        resp.setSupplierTypeName(SupplierTypeEnum.getDesc(resp.getSupplierType()).getDesc());
    }

    /**
     * 对账单编号生成
     * @return String ds
     */
    public String getStatementAccountCode(){
        String today = DateUtils.convert2Str(new Date(), DateUtils.YMDHMS);
        String randomAlphabetic = RandomStringUtils.randomNumeric(3);
        //对账单单号重复问题
        String code = "DZ"+today+randomAlphabetic;
        StatementAccountPageResp statementAccountPageResp = statementAccountDAO.selectAccountInfoByStatementAccountCode(code);
        if(statementAccountPageResp != null){
            code = getStatementAccountCode();
        }
        return code;
    }

    /**
     * 生成对账单
     *
     * @param feeStatementAccountInfo 对账单
     * @param feeCheckInfoSimpleList  账单明细
     * @return int 成功数
     */
    @Transactional(rollbackFor = Exception.class)
    public int generateStatementAccount(FeeStatementAccountInfo feeStatementAccountInfo, List<FeeCheckInfo> feeCheckInfoSimpleList) {
        // 新增对账单
        int count = statementAccountDAO.insertSelective(feeStatementAccountInfo);
        // 更新账单
        String statementAccountCode = feeStatementAccountInfo.getStatementAccountCode();
        int checkInfoCount = this.updateFeeCheckInfoByStatement(feeCheckInfoSimpleList, statementAccountCode);
        if (checkInfoCount != feeCheckInfoSimpleList.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "生成对账单失败！");
        }
        return count;
    }

    /**
     * 更新对账单
     *
     * @param feeStatementAccountInfo 对账单
     * @param feeCheckInfoSimpleList  账单明细
     * @return int 成功数
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateStatementAccount(FeeStatementAccountInfo feeStatementAccountInfo, List<FeeCheckInfo> feeCheckInfoSimpleList) {
        // 新增对账单
        int count = statementAccountDAO.updateByPrimaryKeySelective(feeStatementAccountInfo);
        // 更新账单
        String statementAccountCode = feeStatementAccountInfo.getStatementAccountCode();
        int checkInfoCount = this.updateFeeCheckInfoByStatement(feeCheckInfoSimpleList, statementAccountCode);
        if (checkInfoCount != feeCheckInfoSimpleList.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "更新对账单失败！");
        }
        return count;
    }

    /**
     * 根据生成的对账单，更新归属的账单明细
     *
     * @param feeCheckInfoSimpleList 账单明细简要信息
     * @param statementAccountCode   对账单Code
     * @return int
     */
    private int updateFeeCheckInfoByStatement(List<FeeCheckInfo> feeCheckInfoSimpleList, String statementAccountCode) {
        AtomicInteger count = new AtomicInteger();
        Lists.partition(feeCheckInfoSimpleList, configs.getDbBatchSize())
                .forEach(feeCheckInfoSimplePageList -> {
                    // 单页账单明细IdList
                    List<Long> feeCheckInfoIdList = feeCheckInfoSimplePageList.stream().map(FeeCheckInfo::getId).collect(Collectors.toList());
                    // 更新账单内容
                    FeeCheckInfo updateFeeCheckInfo = new FeeCheckInfo();
                    updateFeeCheckInfo.setStatus(FeeCheckInfoStatus.CHECK_IN.getCode());
                    updateFeeCheckInfo.setStatementAccountCode(statementAccountCode);
                    // 更新账单条件
                    FeeCheckInfoExample feeCheckInfoExample = new FeeCheckInfoExample();
                    feeCheckInfoExample.createCriteria()
                            .andIdIn(feeCheckInfoIdList)
                            .andStatusEqualTo(FeeCheckInfoStatus.WAIT_CHECK.getCode());
                    // 更新并统计成功数
                    count.addAndGet(checkInfoDAO.updateByExampleSelective(updateFeeCheckInfo, feeCheckInfoExample));
                });
        return count.get();
    }

    /**
     * 累加账单明细金额
     *
     * @param feeCheckInfoSimpleList 账单明细简要信息
     * @return BigDecimal
     */
    public BigDecimal calculateStatementAmount(List<FeeCheckInfo> feeCheckInfoSimpleList) {
        return feeCheckInfoSimpleList.stream()
                .map(feeCheckInfo -> new BigDecimal(feeCheckInfo.getCheckAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 多条计提
     * @param req AccrualsReq
     */
    public void accruals(AccrualsReq req) {
        //保护性校验
        List<AccrualReq> accruals = req.getAccruals();
        //不能大于20条
        if (accruals.size() > 20) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "最多支持20条对账单进行计提");
        }
        statusIsInit(accruals);
        isCheck(req);
        //说明没有问题开始计提
        // 定义一个函数Function，该函数将元素对象映射到一个键的集合里
        Function<AccrualReq, List<String>> compositeKey = info ->
                Arrays.asList(info.getBatchNo(), info.getSupplierCode(), info.getBusinessItem());
        // 分组
        Map<List<String>, List<AccrualReq>> groupingMap =
                accruals.stream().collect(Collectors.groupingBy(compositeKey, Collectors.toList()));
        StringBuilder errorMsg = new StringBuilder();
        groupingMap.forEach((key, value) -> {
            //对batchNo，supplierCode，businessItem分组数据加锁
            distributedLock.lock(RedisLockKey.STATEMENT_ACCOUNT_ACCRUALS.getCode() + String.join(Constants.UNDERLINE, key));
            try {
                transactionalStatementService.groupingAccruals(key, value);
            } catch (Exception e) {
                FeeSupplierBasicInfo feeSupplierBasicInfo = supplierService.queryBasicInfoBySupplierCode(key.get(1));
                String name = feeTypeService.getBusinessItemNameByBusinessItemCode(key.get(2));
                String format = String.format("部分计提失败：统一结算系统，【%s】,【%s】,【%s】计提单不存在 ; <br>", feeSupplierBasicInfo.getSupplierShortName(), name, key.get(0));
                log.warn(format, e);
                errorMsg.append(format);
            } finally {
                distributedLock.unlock(RedisLockKey.STATEMENT_ACCOUNT_ACCRUALS.getCode() + String.join(Constants.UNDERLINE, key));
            }
        });
        if(errorMsg.length() > 0){
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), errorMsg.toString());
        }
    }

    /**
     * 对账单数据合规校验
     * @param accruals List<AccrualReq>
     */
    private void statusIsInit(List<AccrualReq> accruals) {
        accruals.forEach(accrual -> {
            String accrualAmount = accrual.getAccrualAmount();
            if(accrualAmount.contains(Constants.POINT)){
                String amountSub = accrualAmount.substring(accrualAmount.indexOf(Constants.POINT) + 1);
                if(amountSub.length() > 2){
                    throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), "单价不能大于两位小数. code:" + accrual.getStatementAccountCode());
                }
            }
        });
        List<String> accountCodeList = accruals.stream().map(AccrualReq::getStatementAccountCode).collect(Collectors.toList());
        //查看对账单状态
        FeeStatementAccountInfoExample example = new FeeStatementAccountInfoExample();
        example.createCriteria().andStatementAccountCodeIn(accountCodeList);
        List<FeeStatementAccountInfo> list = statementAccountDAO.selectByExample(example);
        list.forEach(feeStatementAccountInfo -> {
            if(!StatementAccountStatus.INIT.getCode().equals(feeStatementAccountInfo.getStatus())){
                throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "对账单不能重复计提code:" + feeStatementAccountInfo.getStatementAccountCode());
            }
        });
    }

    /**
     * 检查对账单是否统一范围的全选中
     * @param req AccrualsReq
     */
    private void isCheck(AccrualsReq req) {
        List<AccrualReq> accruals = req.getAccruals();
        if(req.getCheck()){
            StringBuilder buffer = new StringBuilder();
            // 定义一个函数Function，该函数将元素对象映射到一个键的集合里
            Function<AccrualReq, List<String>> compositeKey = info ->
                    Arrays.asList(info.getBatchNo(), info.getSupplierCode(), info.getBusinessItem());
            // 分组
            Map<List<String>, List<AccrualReq>> groupingMap =
                    accruals.stream().collect(Collectors.groupingBy(compositeKey, Collectors.toList()));
            //分组之后，查看每个分组是否获取了所以数据
            groupingMap.forEach((key, value) -> {
                String batchNo = key.get(0);
                String supplierCode = key.get(1);
                String businessItem = key.get(2);
                if(StringUtils.isAnyEmpty(batchNo, supplierCode, businessItem)){
                    throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "对账单计提失败，【批次号】，【供应商编码】，【业务事项】不能为空");
                }
                List<FeeStatementAccountInfo> feeStatementAccountInfos = statementAccountDAO.selectListByBatchNoAndSNameAndBItem(batchNo, supplierCode, businessItem, StatementAccountStatus.INIT.getCode());
                if(CollectionUtils.isEmpty(feeStatementAccountInfos)){
                    throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "对账单计提失败，获取不到初始化的对账单");
                }
                if(value.size() != feeStatementAccountInfos.size()){
                    //说明有同组数据没选中
                    List<String> noCheckList = feeStatementAccountInfos.stream().filter(info -> value.stream().noneMatch(data -> data.getStatementAccountCode().equals(info.getStatementAccountCode()))).map(FeeStatementAccountInfo::getFeeCode).collect(Collectors.toList());
                    FeeSupplierBasicInfo feeSupplierBasicInfo = supplierService.queryBasicInfoBySupplierCode(supplierCode);
                    String name = feeTypeService.getBusinessItemNameByBusinessItemCode(businessItem);
                    List<String> feeNames = feeTypeService.getFeeNameByCode(noCheckList);
                    buffer.append(Constants.LEFT_BRACKET).append(feeSupplierBasicInfo.getSupplierShortName()).append(Constants.RIGHT_BRACKET)
                            .append(Constants.LEFT_BRACKET).append(batchNo).append(Constants.RIGHT_BRACKET).append("批次")
                            .append(Constants.LEFT_BRACKET).append(name).append(Constants.RIGHT_BRACKET).append("业务事项");
                    feeNames.forEach(feeName -> buffer.append(Constants.LEFT_BRACKET).append(feeName).append(Constants.RIGHT_BRACKET));
                    buffer.append("费用类型未全部勾选").append(Constants.SEMICOLON_EN);
                    buffer.append(Constants.BR_LABEL);
                }
            });
            if(buffer.length() > 0){
                buffer.append("请确认是否正常发起?");
                //说明有未勾选项
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), buffer.toString());
            }
        }
    }

    /**
     * 根据结算单号查询对账单信息
     * @param settleAccountCode 结算单号
     * @return List<FeeStatementAccountInfo>
     */
    public List<FeeStatementAccountInfo> getStatementAccountByFinalStatementCode(String settleAccountCode) {
        FeeStatementAccountInfoExample example = new FeeStatementAccountInfoExample();
        example.createCriteria().andSettleAccountCodeEqualTo(settleAccountCode);
        return statementAccountDAO.selectByExample(example);
    }

    /**
     * 作废对账单
     * @param statementAccountCode 对账单单号
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void cancel(String statementAccountCode) {
        distributedLock.lock(RedisLockKey.FEE_STATEMENT_ACCOUNT_CANCEL.getCode() + statementAccountCode);
        try {
            //先校验对账单的状态，只有INIT状态才能作废
            FeeStatementAccountInfo feeStatementAccountInfo = getInfoByStatementAccountCode(statementAccountCode);
            if(feeStatementAccountInfo == null){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "作废失败！根据对账单未找到对应的对账单");
            }
            if(StatementAccountStatus.INIT.getCode().compareTo(feeStatementAccountInfo.getStatus()) != 0){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "作废失败！对账单状态不为INIT");
            }
            //更改对账单状态
            FeeStatementAccountInfo statementAccountInfo = new FeeStatementAccountInfo();
            statementAccountInfo.setStatus(StatementAccountStatus.CANCEL.getCode());
            statementAccountInfo.setUpdatedBy(ParameterThreadLocal.getName());
            FeeStatementAccountInfoExample example = new FeeStatementAccountInfoExample();
            example.createCriteria().andStatusEqualTo(StatementAccountStatus.INIT.getCode())
                                    .andStatementAccountCodeEqualTo(statementAccountCode);
            int count = statementAccountDAO.updateByExampleSelective(statementAccountInfo, example);
            //如果修改条数为1，就说明修改失败，抛异常
            if(1 != count){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "对账单作废失败!");
            }
            //然后再更新对应账单明细数据为未入帐，清空对账单单号
            checkInfoService.resetCheckInfo(statementAccountCode);
        } catch (CjjClientException e) {
            log.warn("StatementAccountService.cancel is fail", e);
            throw e;
        } catch (Exception e) {
            log.warn("StatementAccountService.cancel is fail", e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "对账单作废失败!");
        } finally {
            distributedLock.unlock(RedisLockKey.FEE_STATEMENT_ACCOUNT_CANCEL.getCode() + statementAccountCode);
        }
    }

    /**
     * 对账单金额汇总
     * @param req StatementAccountPageReq
     * @return StatementAccountSumResp
     */
    public StatementAccountSumResp sum(StatementAccountPageReq req) {
        StatementAccountSumReq sumReq = accountConverter.toSumReq(req);
        StatementAccountSumVo sum = statementAccountDAO.sum(sumReq);
        if(sum == null){
            return StatementAccountSumResp.builder()
                            .statementAmountSum(Constants.LINE)
                            .supplierStatementAmountSum(Constants.LINE)
                            .accrualAmountSum(Constants.LINE)
                            .build();
        }
        //数据格式化，保留两位小数
        StatementAccountSumResp resp = new StatementAccountSumResp();
        BigDecimal supplierStatementAmountSum = BigDecimalUtil.formatAmount(sum.getSupplierStatementAmountSum(), 2, RoundingMode.HALF_UP);
        BigDecimal statementAmountSum = BigDecimalUtil.formatAmount(sum.getStatementAmountSum(), 2, RoundingMode.HALF_UP);
        BigDecimal accrualAmountSum = BigDecimalUtil.formatAmount(sum.getAccrualAmountSum(), 2, RoundingMode.HALF_UP);
        resp.setSupplierStatementAmountSum(BigDecimal.ZERO.compareTo(supplierStatementAmountSum) == 0 ? Constants.LINE : BigDecimalUtil.formatMillennials(supplierStatementAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        resp.setStatementAmountSum(BigDecimal.ZERO.compareTo(statementAmountSum) == 0 ? Constants.LINE : BigDecimalUtil.formatMillennials(statementAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        resp.setAccrualAmountSum(BigDecimal.ZERO.compareTo(accrualAmountSum) == 0 ? Constants.LINE : BigDecimalUtil.formatMillennials(accrualAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        return resp;
    }

    /**
     * getInfoByStatementAccountCode
     * @param statementAccountCode 对账单单号
     * @return FeeStatementAccountInfo
     */
    public FeeStatementAccountInfo getInfoByStatementAccountCode(String statementAccountCode){
        FeeStatementAccountInfoExample example = new FeeStatementAccountInfoExample();
        example.createCriteria().andStatementAccountCodeEqualTo(statementAccountCode);
        List<FeeStatementAccountInfo> feeStatementAccountInfos = statementAccountDAO.selectByExample(example);
        if(CollectionUtils.isEmpty(feeStatementAccountInfos)){
            return null;
        }
        return feeStatementAccountInfos.get(0);
    }

    /**
     * 差异率高光阈值
     * @return  0-100
     */
    public Integer highLight() {
        return configs.getHighLightConfig();
    }

    /**
     * 多条对账单对账
     * @param req ReconciliationsReq
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void reconciliations(ReconciliationsReq req) {
        log.info("reconciliations: param:{}", req);
        //构建对账单单号list，对账单不能重复对账，作废对账单不能对账
        List<FeeStatementAccountInfo> feeStatementAccountInfos = new ArrayList<>();
        List<ReconciliationsReq.ReconciliationDataReq> reconciliationReqList = req.getReconciliationReqList();
        //判断多条数据是否是同一批次和同一供应商类型
        List<String> codeList = reconciliationReqList.stream().map(ReconciliationsReq.ReconciliationDataReq::getStatementAccountCode).collect(Collectors.toList());
        List<StatementAccountPageResp> groupByList = statementAccountDAO.selectListGroupByBatchNoAndSupplierType(codeList);
        //list必须只有一个元素
        if(CollectionUtils.isEmpty(groupByList) ){
            throw new CjjClientException(ResponseCode.RECONCILIATIONS_DATA_GROUP_ERROR.getCode(), "根据对账单单号获取不到数据！");
        }
        if(groupByList.size() != 1){
            Set<String> supplierTypes = groupByList.stream().map(StatementAccountPageResp::getSupplierType).collect(Collectors.toSet());
            if(supplierTypes.size() > 1){
                throw new CjjClientException(ResponseCode.RECONCILIATIONS_DATA_GROUP_ERROR.getCode(), "【所选对账单包含多个供应商类型，请重新选择！】");
            }
            Set<String> supplierCodes = groupByList.stream().map(StatementAccountPageResp::getSupplierCode).collect(Collectors.toSet());
            if(supplierCodes.size() > 1){
                throw new CjjClientException(ResponseCode.RECONCILIATIONS_DATA_GROUP_ERROR.getCode(), "【所选对账单包含多个供应商，请重新选择！】");
            }
            Set<String> batchNos = groupByList.stream().map(StatementAccountPageResp::getBatchNo).collect(Collectors.toSet());
            if(batchNos.size() > 1){
                throw new CjjClientException(ResponseCode.RECONCILIATIONS_DATA_GROUP_ERROR.getCode(), "【所选对账单包含多个批次，请重新选择！】");
            }
        }
        String key = RedisLockKey.STATEMENT_ACCOUNT_RECONCILIATIONS.getCode() + groupByList.get(0).getBatchNo() + groupByList.get(0).getSupplierCode() + groupByList.get(0).getSupplierType();
        //多条对账，新增锁
        distributedLock.lock(key);
        try {
            for (ReconciliationsReq.ReconciliationDataReq reconciliationDataReq : reconciliationReqList) {
                FeeStatementAccountInfo feeStatementAccountInfo = queryFeeStatementAccountInfo(reconciliationDataReq.getStatementAccountCode());
                List<Integer> statusList = Lists.newArrayList(StatementAccountStatus.APPROVAL.getCode(),StatementAccountStatus.APPROVAL_DONE.getCode(),StatementAccountStatus.SETTLEMENT.getCode());
                if(Objects.isNull(feeStatementAccountInfo) || statusList.contains(feeStatementAccountInfo.getStatus())){
                    throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "对账单不能重复对账");
                }
                if(StatementAccountStatus.CANCEL.getCode().equals(feeStatementAccountInfo.getStatus())){
                    throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "作废状态对账单不能对账");
                }
                feeStatementAccountInfo.setStatementStandard(reconciliationDataReq.getStatementStandard());
                BigDecimal amountFormat =new BigDecimal(reconciliationDataReq.getSupplierStatementAmount());
                DecimalFormat decimalFormat = new DecimalFormat("0.00#");
                feeStatementAccountInfo.setSupplierStatementAmount(decimalFormat.format(amountFormat));
                feeStatementAccountInfo.setRemark(req.getRemark());
                feeStatementAccountInfo.setUpdatedBy(ParameterThreadLocal.getName());
                feeStatementAccountInfo.setStatus(StatementAccountStatus.APPROVAL.getCode());
                feeStatementAccountInfo.setUpdatedAt(new Date());
                statementAccountDAO.updateByPrimaryKeySelective(feeStatementAccountInfo);
                //材料信息
                supplierService.saveFeeAttachmentsInfo(reconciliationDataReq.getStatementAccountCode(),String.valueOf(Constants.TWO),req.getAttachmentReq());
                feeStatementAccountInfos.add(feeStatementAccountInfo);
            }
            //发起bpm流程
            startReconciliationBpm(feeStatementAccountInfos, req.getAttachmentReq());
        } catch (CjjException e) {
            log.warn("reconciliations is fail", e);
            throw e;
        } catch (Exception e){
            log.warn("reconciliations is fail", e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "对账单多条对账失败！");
        }finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 开始Bpm对账申请
     * @param feeStatementAccountInfos feeStatementAccountInfos
     * @param attachmentReqList attachmentReqList
     */
    private void startReconciliationBpm(List<FeeStatementAccountInfo> feeStatementAccountInfos, List<AttachmentReq> attachmentReqList) {
        Map<String, Object> variables = new HashMap<>();
        Map<String, Object> dataMap = new HashMap<>();//主表数据放到dataMap里面 K—表字段名
        Map<String, Object> dataJsonMap = new HashMap<>();
        List<UploadAttachmentResp> files = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(attachmentReqList)){
            attachmentReqList.forEach(info->{
                UploadAttachmentResp uploadAttachmentResp =new UploadAttachmentResp();
                uploadAttachmentResp.setFileName(info.getFileName());
                uploadAttachmentResp.setOssUrl(domain+"/fee/attachment/download?ossUrl="+info.getOssUrl());
                files.add(uploadAttachmentResp);
            });
            dataJsonMap.put("ATTACHMENT",files);
        }
        dataJsonMap.put("REMARK",feeStatementAccountInfos.get(0).getRemark());
        //根据对账单code获取对账单信息
        List<StatementAccountInfoBpmVo> voList = new ArrayList<>();
        BigDecimal supplierStatementAmountSum = BigDecimal.ZERO;
        BigDecimal statementAmountSum = BigDecimal.ZERO;
        List<String> codeList = new ArrayList<>();
        for (FeeStatementAccountInfo info : feeStatementAccountInfos) {
            StatementAccountInfoBpmVo bpmVo = getStatementAccountByBpm(info.getStatementAccountCode());
            if(Objects.isNull(bpmVo)){
                log.warn("未获取到对账单信息[{}]等待下次处理", info);
                return;
            }
            codeList.add(bpmVo.getStatementAccountCode());
            voList.add(bpmVo);
            supplierStatementAmountSum = supplierStatementAmountSum.add(BigDecimalUtil.getBigDecimal(bpmVo.getSupplierStatementAmount()));
            statementAmountSum = statementAmountSum.add(BigDecimalUtil.getBigDecimal(bpmVo.getStatementAmount()));
        }
        String titleName = voList.get(0).getSupplierShortName() + Constants.LINE + voList.get(0).getBatchNo() + Constants.LINE + Constants.BPM_TITLE_NAME_SUFFIX;
        dataJsonMap.put("STATEMENT_ACCOUNT_INFO_BPM_VO", voList); //K是子表表名
        //将主表数据的Map放到K为dataMap里面，K是固定的
        dataJsonMap.put("SUPPLIER_STATEMENT_AMOUNT_SUM",BigDecimalUtil.formatMillennials(supplierStatementAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        dataJsonMap.put("STATEMENT_AMOUNT_SUM",BigDecimalUtil.formatMillennials(statementAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        dataJsonMap.put("TITLE_NAME", titleName);
        dataMap.put("dataJson", JSONObject.toJSONString(dataJsonMap));
        dataMap.put("supplierTypeName", voList.get(0).getSupplierTypeName());
        variables.put("dataMap", dataMap);
        requestBpm(variables, codeList, titleName);
    }

    /**
     * 构建bpm需要的数据结构
     * @param statementAccountCode statementAccountCode
     * @return StatementAccountInfoBpmVo
     */
    private StatementAccountInfoBpmVo getStatementAccountByBpm(String statementAccountCode) {
        StatementAccountPageResp resp = statementAccountDAO.selectAccountInfoByStatementAccountCode(statementAccountCode);
        if(resp == null){
            return null;
        }
        //拼接成对账单BPM信息
        StatementAccountInfoBpmVo vo = new StatementAccountInfoBpmVo();
        vo.setBatchNo(resp.getBatchNo());
        vo.setFeeCode(resp.getFeeCode());
        vo.setStatementAccountCode(resp.getStatementAccountCode());
        vo.setFeeName(resp.getFeeName());
        vo.setSupplierCode(resp.getSupplierCode());
        vo.setSupplierShortName(resp.getSupplierShortName());
        String formatDate = DateUtils.convert2Str(resp.getCycleBeginTime(), DateUtils.YMD2) + Constants.BREAK_LINE + DateUtils.convert2Str(resp.getCycleEndTime(), DateUtils.YMD2);
        vo.setCycleTime(formatDate);
        vo.setBusinessItemName(feeTypeService.getBusinessItemNameByBusinessItemCode(resp.getBusinessItem()));
        vo.setStatementStandard(resp.getStatementStandard() == 1 ? "以甲方为准" : "以供应商为准");
        BigDecimal statementAmount = BigDecimalUtil.getBigDecimal(resp.getStatementAmount());
        BigDecimal supplierStatementAmount = BigDecimalUtil.getBigDecimal(resp.getSupplierStatementAmount());
        BigDecimal result = supplierStatementAmount.subtract(statementAmount).divide(statementAmount, 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        result = BigDecimalUtil.formatAmount(result, 2, RoundingMode.HALF_UP);
        vo.setDifferenceRate(result + Constants.LIKE);
        BigDecimal abs = result.abs();
        vo.setHighLight(abs.compareTo(new BigDecimal(configs.getHighLightConfig())) >= 0);
        vo.setStatementAmount(BigDecimalUtil.formatAmount(statementAmount, 2, RoundingMode.HALF_UP).toString());
        vo.setSupplierStatementAmount(BigDecimalUtil.formatAmount(supplierStatementAmount, 2, RoundingMode.HALF_UP).toString());
        vo.setSupplierTypeName(SupplierTypeEnum.getDesc(resp.getSupplierType()).getDesc());
        return vo;
    }

    /**
     * 请求Bpm
     * @param variables variables
     * @param statementAccountCodes statementAccountCodes
     */
    private void requestBpm(Map<String, Object> variables, List<String> statementAccountCodes, String titleName){
        BpmProcessKeyBo processKeyBo = configs.getProcessKeyBo();
        String summary = processKeyBo.getProcessSummary();
        Integer dueDate = processKeyBo.getProcessDueDays();
//        String processIssue = processKeyBo.getProcessIssue();
        String processKey = processKeyBo.getProcessKey();
        ProcessInstanceReq instanceReq = ProcessInstanceReq.builder()
                .issue(titleName)
                .summary(summary)
                .dueDate(DateUtils.addDays(new Date(), dueDate == null ? 1 : dueDate))
                .processKey(processKey)
                .variables(variables)
                .build();
        ProcessInstanceResp instanceResp;
        try {
            log.info("[{}]发起BPM流程接口startProcess请求参数：{}", ParameterThreadLocal.getUid(), JSON.toJSONString(instanceReq));
            instanceResp = flowplusFeignDelegator.startProcessV2(instanceReq);
            log.info("发起BPM流程接口startProcess响应结果：{}", JSON.toJSONString(instanceResp));
        }catch (Exception e) {
            log.error("发起BPM流程接口startProcess发生异常：", e.getCause());
            throw new CjjServerException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), e.getMessage());
        }
        // BPM结果处理
        if (instanceResp == null || StringUtils.isEmpty(instanceResp.getId())){
            // 响应错误
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "发起BPM流程接口startProcess时响应结果错误");
        }
        //保持bpm信息
        statementAccountCodes.forEach(code ->{
            bpmLogInfoService.saveBpmLogInfo(code,instanceResp);
        });

    }

    /**
     * 手动触发Job
     * @param req RunJobReq
     */
    public void runJob(RunJobReq req) {
        log.info("[{}]手动触发Job,param:{}", ParameterThreadLocal.getUid(), req);
        //name为账单明细导入Job的时候，batchNo为必填
        String bizScene = req.getBizScene();
        String batchNo = req.getBatchNo();
        String jobName = req.getJobName();
        if(JobNameEnum.CHECK_INFO_IMPORT_JOB.getCode().equals(jobName)){
            if(StringUtils.isEmpty(batchNo)){
                throw new CjjClientException(ResponseCode.BATCHNO_IS_NULL.getCode(), ResponseCode.BATCHNO_IS_NULL.getMsg());
            }
        }
        //jobName和Bizscene必须在枚举中
        JobNameEnum jobNameEnum = JobNameEnum.getByCode(jobName);
        BizSceneEnum bizSceneEnum = BizSceneEnum.getByCode(bizScene);
        if(Objects.isNull(jobNameEnum) || Objects.isNull(bizSceneEnum)){
            throw new CjjClientException(ResponseCode.JOB_NAME_OR_BIZ_SCENE_ERROR.getCode(), ResponseCode.JOB_NAME_OR_BIZ_SCENE_ERROR.getMsg());
        }
        if(StringUtils.isNotEmpty(batchNo) && batchNo.length() != 11){
            throw new CjjClientException(ResponseCode.BATCHNO_IS_FAIL.getCode(), ResponseCode.BATCHNO_IS_FAIL.getMsg());
        }

        JobExecutor bean = context.getBean(jobName, JobExecutor.class);
        bean.execute(JSON.toJSONString(req));
    }

    /**
     * 分片查询获取对账单信息：状态：已对账， 创建时间为3个月之内
     * @param shardingTotal shardingTotal
     * @param shardingItem shardingItem
     * @return List<FeeStatementAccountInfo>
     */
    public List<FeeStatementAccountInfo> shardingFeeStatementAccountInfo(Integer shardingTotal, Integer shardingItem){
        Date today = DateUtils.currentDay();
        Date statementGenerateTime = DateUtils.subtractDays(today, 90);
        return statementAccountDAO.shardingInfoByStatusAndTime(shardingTotal, shardingItem, statementGenerateTime);
    }

    /**
     * 分页查询账单明细+根据结算单号再查询
     * @param req StatementAccountPageReq
     * @return PageResponse<StatementAccountPageResp>
     */
    public PageResponse<StatementAccountPageResp> pageAddSettleAccountCode(StatementAccountPageReq req) {
        Page<StatementAccountPageResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        if(req.getCycleBeginTime()!=null){
            req.setCycleBeginTime(DateUtils.getTimeAtStartOfDay(req.getCycleBeginTime()));
        }
        if(req.getCycleEndTime()!=null){
            req.setCycleEndTime(DateUtils.getTimeAtEndOfDay(req.getCycleEndTime()));
        }
        List<StatementAccountPageResp> res=statementAccountDAO.pageAddSettleAccountCode(req);
        buildstatementAccountByBusinessItem(res);
        return PageResponse.of(page.getTotal(), page.getPages(), res);
    }
}
