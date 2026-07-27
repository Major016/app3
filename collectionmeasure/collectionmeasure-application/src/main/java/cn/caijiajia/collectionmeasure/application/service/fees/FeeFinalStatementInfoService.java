package cn.caijiajia.collectionmeasure.application.service.fees;

import cn.caijiajia.collectionmeasure.application.converter.fees.FeeFinalStatementInfoConverter;
import cn.caijiajia.collectionmeasure.application.converter.fees.StatementAccountConverter;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.domain.enums.StatementAccountStatus;
import cn.caijiajia.collectionmeasure.domain.enums.SupplierTypeEnum;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.dto.vo.FinalStatementInfoSumVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeFinalStatementInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeSettleItemInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.StatementAccountDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FeeFinalStatementInfoService {

    @Resource
    private FeeFinalStatementInfoDAO statementInfoDAO;
    @Resource
    private FeeSettleItemInfoDAO settleItemInfoDAO;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private StatementAccountDAO statementAccountDAO;
    @Resource
    private StatementAccountConverter accountConverter;
    @Resource
    private FeeFinalStatementInfoConverter statementInfoConverter;
    @Resource
    private FeeTypeService feeTypeService;
    @Resource
    private SupplierService supplierService;
    @Resource
    private TransactionalStatementService transactionalStatementService;
    @Resource
    private StatementAccountService statementAccountService;

    /**
     *  新增结算单
     * @param req FinalStatementInfoAddReq
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void add(FinalStatementInfoAddReq req){
        String feeCode = req.getFinalStatementBasicInfo().getFeeCode();
        distributedLock.lock(RedisLockKey.FEE_FINAL_STATEMENT_INFO_ADD.getCode()+req.getType()+ feeCode);
        try {
            List<String> statementAccountCodes = req.getFinalStatementBasicInfo().getStatementAccountCodes();
            //校验所选费用类型是否跟对账单是否一致
            if(CollectionUtils.isNotEmpty(statementAccountCodes)){
                //因为是一对一的关系，只会有一个对账单
                List<FeeStatementAccountInfo> statementAccountInfos = this.queryStatementAccountInfos(statementAccountCodes);
                statementAccountInfos.forEach(info -> {
                    if(!feeCode.equals(info.getFeeCode())){
                        throw new CjjClientException(ResponseCode.FEE_CODE_EQUAL_FAIL.getCode(), ResponseCode.FEE_CODE_EQUAL_FAIL.getMsg());
                    }
                    String settleBatchNo = DateUtils.convert2Str(req.getFinalStatementBasicInfo().getSettleBeginTime(), DateUtils.YM);
                    if(!info.getBatchNo().equals(settleBatchNo)){
                        throw new CjjClientException(ResponseCode.FEE_CODE_EQUAL_FAIL.getCode(), ResponseCode.FEE_CODE_EQUAL_FAIL.getMsg());
                    }
                });
            }
            FeeFinalStatementInfo finalStatementInfo =new FeeFinalStatementInfo();
            buildFeeFinalStatementInfo(finalStatementInfo,req);
            //结算单编号为空新增 不为空更新
            if(StringUtils.isEmpty(req.getSettleAccountCode())){
                finalStatementInfo.setSettleAccountCode(this.getSettleAccountCode(new Date()));
                try {
                    statementInfoDAO.insertSelective(finalStatementInfo);
                } catch (Exception e) {
                    //保存失败，应该是因为结算单重复。重新生成结算单
                    finalStatementInfo.setSettleAccountCode(this.getSettleAccountCode(new Date()));
                    statementInfoDAO.insertSelective(finalStatementInfo);
                }
            }else{
                //更新或者提交结算
                FeeFinalStatementInfoExample example=new FeeFinalStatementInfoExample();
                example.createCriteria().andSettleAccountCodeEqualTo(req.getSettleAccountCode());
                List<FeeFinalStatementInfo> finalStatementInfos = statementInfoDAO.selectByExample(example);
                if(CollectionUtils.isNotEmpty(finalStatementInfos)){
                    FeeFinalStatementInfo feeFinalStatementInfo = finalStatementInfos.get(0);
                    finalStatementInfo.setId(feeFinalStatementInfo.getId());
                    finalStatementInfo.setSettleGenerateTime(feeFinalStatementInfo.getSettleGenerateTime());
                    finalStatementInfo.setSettleAccountCode(req.getSettleAccountCode());
                    finalStatementInfo.setUpdatedAt(new Date());
                    statementInfoDAO.updateByPrimaryKeySelective(finalStatementInfo);

                    FeeSettleItemInfoExample itemInfoExample =new FeeSettleItemInfoExample();
                    itemInfoExample.createCriteria().andSettleAccountCodeEqualTo(req.getSettleAccountCode());
                    List<FeeSettleItemInfo> feeSettleItemInfos = settleItemInfoDAO.selectByExample(itemInfoExample);
                    if(CollectionUtils.isNotEmpty(feeSettleItemInfos)){
                        itemInfoExample.createCriteria().andIdIn(feeSettleItemInfos.stream().map(FeeSettleItemInfo::getId).collect(Collectors.toList()));
                        settleItemInfoDAO.deleteByExample(itemInfoExample);
                    }
                }
            }
            //调整费用项不为空
            if(CollectionUtils.isNotEmpty(req.getFinalStatementBasicInfo().getSettleItems())){
                List<FinalStatementInfoAddReq.SettleItem> settleItems = req.getFinalStatementBasicInfo().getSettleItems();
                List<FeeSettleItemInfo> feeSettleItemInfos = settleItems.stream().map(item -> {
                    FeeSettleItemInfo settleItemInfo = new FeeSettleItemInfo();
                    settleItemInfo.setAdjustItem(item.getAdjustItem());
                    settleItemInfo.setSettleAccountCode(finalStatementInfo.getSettleAccountCode());
                    settleItemInfo.setAdjustAmount(item.getAdjustAmount());
                    settleItemInfo.setIsDeleted(Boolean.FALSE);
                    settleItemInfo.setRemark(item.getRemark());
                    return settleItemInfo;
                }).collect(Collectors.toList());
                feeSettleItemInfos.forEach(item->{
                    settleItemInfoDAO.insertSelective(item);
                });
            }
            //更新对账单信息
            String settleAccountCode = req.getSettleAccountCode();
            if(CollectionUtils.isNotEmpty(statementAccountCodes)){
                //还要获取结算单下旧的对账单进行对比，获取旧数据跟新数据对比，旧数据跟新数据对应不上的数据，要重置
                if(StringUtils.isNotEmpty(settleAccountCode)){
                    List<FeeStatementAccountInfo> oldAccountInfoList = statementAccountService.getStatementAccountByFinalStatementCode(settleAccountCode);
                    if(CollectionUtils.isNotEmpty(oldAccountInfoList)){
                        List<FeeStatementAccountInfo> resetInfos = oldAccountInfoList.stream().filter(info -> !statementAccountCodes.contains(info.getStatementAccountCode())).collect(Collectors.toList());
                        if(CollectionUtils.isNotEmpty(resetInfos)){
                            resetInfos.forEach(info->{
                                info.setUpdatedAt(new Date());
                                info.setSettleAccountCode("");
                                info.setStatementUpdatedTime(new Date());
                                info.setStatus(StatementAccountStatus.APPROVAL_DONE.getCode());
                                statementAccountDAO.updateByPrimaryKey(info);
                            });
                        }
                    }
                }
                List<FeeStatementAccountInfo> statementAccountInfos = this.queryStatementAccountInfos(statementAccountCodes);
                statementAccountInfos.forEach(info->{
                    info.setUpdatedAt(new Date());
                    info.setSettleAccountCode(finalStatementInfo.getSettleAccountCode());
                    info.setStatementUpdatedTime(new Date());
//                    if(req.getType().equals("2")){
                    info.setStatus(StatementAccountStatus.SETTLEMENT.getCode());
//                    }
                    statementAccountDAO.updateByPrimaryKey(info);
                });
            } else{
                if(StringUtils.isNotEmpty(settleAccountCode)){
                    List<FeeStatementAccountInfo> oldAccountInfoList = statementAccountService.getStatementAccountByFinalStatementCode(settleAccountCode);
                    if(CollectionUtils.isNotEmpty(oldAccountInfoList)){
                        oldAccountInfoList.forEach(info->{
                            info.setUpdatedAt(new Date());
                            info.setSettleAccountCode("");
                            info.setStatementUpdatedTime(new Date());
                            info.setStatus(StatementAccountStatus.APPROVAL_DONE.getCode());
                            statementAccountDAO.updateByPrimaryKey(info);
                        });
                    }
                }
            }
        }catch (Exception e){
            log.error("新增结算单异常",e);
            if(e instanceof CjjClientException){
                throw e;
            }
            throw new CjjClientException(ResponseCode.FEE_FINAL_STATEMENT_INFO_ERROR.getCode(), ResponseCode.FEE_FINAL_STATEMENT_INFO_ERROR.getMsg());
        }finally {
            distributedLock.unlock(RedisLockKey.FEE_FINAL_STATEMENT_INFO_ADD.getCode()+req.getType()+ feeCode);
        }
    }

    /**
     * 构建结算单
     * @param finalStatementInfo finalStatementInfo
     * @param req FinalStatementInfoAddReq
     */
    private void buildFeeFinalStatementInfo(FeeFinalStatementInfo finalStatementInfo, FinalStatementInfoAddReq req) {
        finalStatementInfo.setFeeCode(req.getFinalStatementBasicInfo().getFeeCode());
        finalStatementInfo.setSettleAmount(req.getFinalStatementBasicInfo().getSettleAmount());
        finalStatementInfo.setSettleBatchNo(DateUtils.convert2Str(req.getFinalStatementBasicInfo().getSettleBeginTime(),DateUtils.YM));
        finalStatementInfo.setSettleBeginTime(DateUtils.getTimeAtStartOfDay(req.getFinalStatementBasicInfo().getSettleBeginTime()));
        finalStatementInfo.setSettleEndTime(DateUtils.getTimeAtEndOfDay(req.getFinalStatementBasicInfo().getSettleEndTime()));
        finalStatementInfo.setSettleGenerateTime(new Date());
        finalStatementInfo.setStatementTime(Integer.parseInt(req.getType())==2?new Date():null);
        finalStatementInfo.setUpdatedBy(ParameterThreadLocal.getName());
        finalStatementInfo.setCreatedBy(ParameterThreadLocal.getName());
        finalStatementInfo.setStatus(Integer.valueOf(req.getType()));

        //现在的结算单和对账单是1对1的关系
        String statementAccountCode = req.getFinalStatementBasicInfo().getStatementAccountCodes().get(0);
        FeeStatementAccountInfo accountInfo = statementAccountService.getInfoByStatementAccountCode(statementAccountCode);
        if(Objects.nonNull(accountInfo)){
            finalStatementInfo.setBusinessItem(accountInfo.getBusinessItem());
        }
    }

    /**
     * 生成结算单号
     * @return String
     */
    public String getSettleAccountCode(Date date){
        String today = DateUtils.convert2Str(date, DateUtils.YMDHMS);
        String randomAlphabetic = RandomStringUtils.randomNumeric(3);
        String settleAccountCode = "JS"+today+randomAlphabetic;
        //对账单单号重复问题
        String exist = statementInfoDAO.selectStatementAccountCodeBySettleAccountCode(settleAccountCode);
        if(StringUtils.isNotEmpty(exist)){
            //给日期添加5s
            date = DateUtils.addSecond(date, 5);
            settleAccountCode = getSettleAccountCode(date);
        }
        return settleAccountCode;
    }

    /**
     * 根据对账单号查询对账单信息
     * @param statementAccountCodes statementAccountCodes
     * @return List<FeeStatementAccountInfo>
     */
    public List<FeeStatementAccountInfo> queryStatementAccountInfos(List<String> statementAccountCodes){
         FeeStatementAccountInfoExample example =new FeeStatementAccountInfoExample();
         example.createCriteria().andStatementAccountCodeIn(statementAccountCodes);
         return statementAccountDAO.selectByExample(example);
    }

    /**
     * 分页查询结算单
     * @param req FinalStatementPageReq
     * @return PageResponse<FinalStatementPageResp>
     */
    public PageResponse<FinalStatementPageResp> page(FinalStatementPageReq req) {
        Page<FinalStatementPageResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        if(req.getSettleBeginTime()!=null){
            req.setSettleBeginTime(DateUtils.getTimeAtStartOfDay(req.getSettleBeginTime()));
        }
        if(req.getSettleEndTime()!=null){
            req.setSettleEndTime(DateUtils.getTimeAtEndOfDay(req.getSettleEndTime()));
        }
        CompletableFuture<FinalStatementInfoSumResp> future = CompletableFuture.supplyAsync(() -> sum(req));
        List<FinalStatementPageResp> res = statementInfoDAO.page(req);
        buildstatementAccountByBusinessItem(res);
        return PageResponse.of(page.getTotal(), page.getPages(), res, future.join());
    }

    /**
     * 根据业务事项换取业务名称
     * @param res List<FinalStatementPageResp>
     */
    private void buildstatementAccountByBusinessItem(List<FinalStatementPageResp> res){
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
     * 结算单汇总
     * @param settleAccountCode settleAccountCode
     * @return FinalStatementInfoSumResp
     */
    public StatementInfoResp statementInfo(String settleAccountCode){
        StatementInfoResp statementInfoResp=new StatementInfoResp();
        FinalStatementPageResp res=statementInfoDAO.selectStatementInfoBySettleAccountCode(settleAccountCode);
        if(!Objects.isNull(res)){
            //结算单基本信息
            StatementInfoResp.StatementBaseInfo baseInfo=statementInfoConverter.toStatementBaseInfo(res);
            statementInfoResp.setBaseInfo(baseInfo);
            //对账单信息
            StatementAccountPageResp statementAccountPageResp = statementAccountDAO.selectAccountInfoBySettleAccountCode(settleAccountCode);
            if(!Objects.isNull(statementAccountPageResp)){
                StatementInfoResp.StatementAccountInfo accountInfo = accountConverter.toAccountInfo(statementAccountPageResp);
                statementInfoResp.setStatementAccountInfo(accountInfo);
            }
            //调整事项
            FeeSettleItemInfoExample infoExample=new FeeSettleItemInfoExample();
            infoExample.createCriteria().andSettleAccountCodeEqualTo(settleAccountCode);
            List<FeeSettleItemInfo> feeSettleItemInfos = settleItemInfoDAO.selectByExample(infoExample);
            if(CollectionUtils.isNotEmpty(feeSettleItemInfos)){
                List<StatementInfoResp.SettleItem> settleItems = feeSettleItemInfos.stream().map(info -> StatementInfoResp.SettleItem.builder().adjustAmount(info.getAdjustAmount())
                        .adjustItem(info.getAdjustItem()).remark(info.getRemark()).build()).collect(Collectors.toList());
                statementInfoResp.setSettleItems(settleItems);
            }
            return statementInfoResp;
        }
        return null;
    }

    /**
     * 多条结算单结算
     * @param req FinalStatementInfoReq
     */
    public void statementInfos(FinalStatementInfoReq req) {
        statementInfosStatusIsInit(req.getSettleAccountReqList());
        isCheck(req);
        //说明没有问题开始结算
        List<SettleAccountReq> accountReqList = req.getSettleAccountReqList();
        // 定义一个函数Function，该函数将元素对象映射到一个键的集合里
        Function<SettleAccountReq, List<String>> compositeKey = info ->
                Arrays.asList(info.getBatchNo(), info.getSupplierCode(), info.getBusinessItem());
        // 分组
        Map<List<String>, List<SettleAccountReq>> groupingMap =
                accountReqList.stream().collect(Collectors.groupingBy(compositeKey, Collectors.toList()));
        StringBuilder errorMsg = new StringBuilder();
        groupingMap.forEach((key, accountReqs) -> {
            //对batchNo，supplierCode，businessItem分组数据加锁
            distributedLock.lock(RedisLockKey.FEE_FINAL_STATEMENT_INFOS.getCode() + String.join(Constants.UNDERLINE, key));
            try {
                transactionalStatementService.groupingStatementInfos(key, accountReqs);
            } catch (Exception e) {
                FeeSupplierBasicInfo feeSupplierBasicInfo = supplierService.queryBasicInfoBySupplierCode(key.get(1));
                String name = feeTypeService.getBusinessItemNameByBusinessItemCode(key.get(2));
                String format = String.format("部分结算失败：统一结算系统，【%s】,【%s】,【%s】结算单不存在 ; <br>", feeSupplierBasicInfo.getSupplierShortName(), name, key.get(0));
                log.warn(format, e);
                errorMsg.append(format);
            } finally {
                distributedLock.unlock(RedisLockKey.FEE_FINAL_STATEMENT_INFOS.getCode() + String.join(Constants.UNDERLINE, key));
            }
        });
        if(errorMsg.length() > 0){
            throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), errorMsg.toString());
        }
    }

    /**
     * 结算单结算前检查
     * @param statementInfos List<SettleAccountReq>
     */
    private void statementInfosStatusIsInit(List<SettleAccountReq> statementInfos) {
        List<String> accountCodeList = statementInfos.stream().map(SettleAccountReq::getSettleAccountCode).collect(Collectors.toList());
        //查看对账单状态
        FeeFinalStatementInfoExample example = new FeeFinalStatementInfoExample();
        example.createCriteria().andSettleAccountCodeIn(accountCodeList);
        List<FeeFinalStatementInfo> list = statementInfoDAO.selectByExample(example);
        list.forEach(feeFinalStatementInfo -> {
            if(Constants.ONE != feeFinalStatementInfo.getStatus()){
                throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "结算单已结算。code:" + feeFinalStatementInfo.getSettleAccountCode());
            }
        });
    }

    /**
     * 检查结算单同一纬度下是否全部选中
     * @param req FinalStatementInfoReq
     */
    private void isCheck(FinalStatementInfoReq req) {
        List<SettleAccountReq> list = req.getSettleAccountReqList();
        if(req.getCheck()){
            StringBuilder buffer = new StringBuilder();
            // 定义一个函数Function，该函数将元素对象映射到一个键的集合里
            Function<SettleAccountReq, List<String>> compositeKey = info ->
                    Arrays.asList(info.getBatchNo(), info.getSupplierCode(), info.getBusinessItem());
            // 分组
            Map<List<String>, List<SettleAccountReq>> groupingMap =
                    list.stream().collect(Collectors.groupingBy(compositeKey, Collectors.toList()));
            //分组之后，查看每个分组是否获取了所以数据
            groupingMap.forEach((key, value) -> {
                String batchNo = key.get(0);
                String supplierCode = key.get(1);
                String businessItem = key.get(2);
                if(StringUtils.isAnyEmpty(batchNo, supplierCode, businessItem)){
                    throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "结算单结算失败，【批次号】，【供应商编码】，【业务事项】不能为空");
                }
                List<FeeFinalStatementInfo> feeFinalStatementInfos = statementInfoDAO.selectFinalStatementListByBatchNoAndSCodeAndBItem(batchNo, supplierCode, businessItem, Constants.ONE);
                if(CollectionUtils.isEmpty(feeFinalStatementInfos)){
                    throw new CjjClientException(ResponseCode.FEE_STATEMENT_ACCOUNT_ERROR.getCode(), "结算单结算失败，获取不到未结算的结算单");
                }
                if(value.size() != feeFinalStatementInfos.size()){
                    //说明有同组数据没选中
                    List<String> noCheckList = feeFinalStatementInfos.stream().filter(info -> value.stream().noneMatch(data -> data.getSettleAccountCode().equals(info.getSettleAccountCode()))).map(FeeFinalStatementInfo::getFeeCode).collect(Collectors.toList());
                    FeeSupplierBasicInfo feeSupplierBasicInfo = supplierService.queryBasicInfoBySupplierCode(supplierCode);
                    String name = feeTypeService.getBusinessItemNameByBusinessItemCode(businessItem);
                    List<String> feeNames = feeTypeService.getFeeNameByCode(noCheckList);
                    buffer.append(Constants.LEFT_BRACKET).append(feeSupplierBasicInfo.getSupplierShortName()).append(Constants.RIGHT_BRACKET)
                            .append(Constants.LEFT_BRACKET).append(batchNo).append(Constants.RIGHT_BRACKET).append("批次")
                            .append(Constants.LEFT_BRACKET).append(name).append(Constants.RIGHT_BRACKET).append("业务事项");
                    feeNames.forEach(feeName -> buffer.append(Constants.LEFT_BRACKET).append(feeName).append(Constants.RIGHT_BRACKET));
                    buffer.append("费用类型未勾选").append(Constants.SEMICOLON_EN);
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
     * 结算单结算金额汇总
     * @param req FinalStatementPageReq
     * @return FinalStatementInfoSumResp
     */
    public FinalStatementInfoSumResp sum(FinalStatementPageReq req) {
        FinalStatementSumReq finalStatementSumReq = statementInfoConverter.toFinalStatementSumReq(req);
        FinalStatementInfoSumVo vo = statementInfoDAO.sum(finalStatementSumReq);
        if(vo == null){
            return FinalStatementInfoSumResp.builder().settleAmountSum(Constants.LINE).build();
        }
        FinalStatementInfoSumResp resp = new FinalStatementInfoSumResp();
        BigDecimal settleAmountSum = BigDecimalUtil.formatAmount(vo.getSettleAmountSum(), 2, RoundingMode.HALF_UP);
        //数据格式化，保留两位小数
        resp.setSettleAmountSum(BigDecimal.ZERO.compareTo(settleAmountSum) == 0 ? Constants.LINE : BigDecimalUtil.formatMillennials(settleAmountSum, BigDecimalUtil.MILLENNIALS_TWO_DECIMAL));
        return resp;
    }

    /**
     * 根据对账单构建结算单
     * @param info FeeStatementAccountInfo
     * @return FeeFinalStatementInfo
     */
    public FeeFinalStatementInfo buildFinalStatementInfo(FeeStatementAccountInfo info) {
        Date now = new Date();
        Date cycleBeginTime = info.getCycleBeginTime();
        Integer statementStandard = info.getStatementStandard();
        FeeFinalStatementInfo finalStatementInfo = new FeeFinalStatementInfo();
        finalStatementInfo.setFeeCode(info.getFeeCode());
        finalStatementInfo.setSettleBatchNo(DateUtils.convert2Str(cycleBeginTime,DateUtils.YM));
        finalStatementInfo.setSettleBeginTime(DateUtils.getTimeAtStartOfDay(cycleBeginTime));
        finalStatementInfo.setSettleEndTime(DateUtils.getTimeAtEndOfDay(info.getCycleEndTime()));
        finalStatementInfo.setSettleGenerateTime(now);
        finalStatementInfo.setCreatedAt(now);
        finalStatementInfo.setUpdatedAt(now);
        finalStatementInfo.setUpdatedBy(Constants.SYSTEM);
        finalStatementInfo.setCreatedBy(Constants.SYSTEM);
        finalStatementInfo.setStatus(1);
        finalStatementInfo.setBusinessItem(info.getBusinessItem());
        finalStatementInfo.setSettleAccountCode(this.getSettleAccountCode(new Date()));
        //判断金额时已数禾为主还是供应商为主
        if(Objects.isNull(statementStandard)){
            finalStatementInfo.setSettleAmount(info.getStatementAmount());
        } else {
            if(Constants.ONE == statementStandard){
                //数禾主
                finalStatementInfo.setSettleAmount(info.getStatementAmount());
            }else{
                //供应商主
                finalStatementInfo.setSettleAmount(info.getSupplierStatementAmount());
            }
        }
        return finalStatementInfo;
    }

    /**
     * 插入结算单，并更新对账单
     * @param finalStatementInfo FeeFinalStatementInfo
     * @param statementAccountId 对账单id
     * @return int
     */
    public int insertFinalStatementInfo(FeeFinalStatementInfo finalStatementInfo, Long statementAccountId) {
        int count = 0;
        try {
            count = statementInfoDAO.insert(finalStatementInfo);
        } catch (Exception e) {
            //插入失败，可能是因为对应结算单号已存在
            finalStatementInfo.setSettleAccountCode(this.getSettleAccountCode(new Date()));
            count = statementInfoDAO.insert(finalStatementInfo);
        }
        //更新对应对账单
        FeeStatementAccountInfo statementAccountInfo = new FeeStatementAccountInfo();
        statementAccountInfo.setId(statementAccountId);
        statementAccountInfo.setSettleAccountCode(finalStatementInfo.getSettleAccountCode());
        statementAccountInfo.setStatus(StatementAccountStatus.SETTLEMENT.getCode());
        statementAccountInfo.setStatementUpdatedTime(new Date());
        statementAccountInfo.setUpdatedBy(Constants.SYSTEM);
        try {
            int res = statementAccountDAO.updateByPrimaryKeySelective(statementAccountInfo);
            if(res != 1){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "结算单插入，对账单修改失败！");
            }
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "结算单插入，对账单修改失败！");
        }
        return count;
    }
}
