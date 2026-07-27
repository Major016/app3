package cn.caijiajia.collectionmeasure.application.job.fees;

import cn.caijiajia.collectionmeasure.application.job.AbstractJobHandler;
import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.application.job.context.impl.StatementAccountJobContext;
import cn.caijiajia.collectionmeasure.application.service.fees.FeeTypeService;
import cn.caijiajia.collectionmeasure.application.service.fees.StatementAccountService;
import cn.caijiajia.collectionmeasure.application.utils.BigDecimalUtil;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.JsonUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.CheckInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeTypeInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.StatementAccountDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BatchJobStatus;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeStatementAccountInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeTypeInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.ArrayUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对账单计算Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CalculateStatementAccountService extends AbstractJobHandler<StatementAccountJobContext> {
    @Resource
    private FeeTypeInfoDAO feeTypeInfoDAO;
    @Resource
    private CheckInfoDAO checkInfoDAO;
    @Resource
    private StatementAccountService statementAccountService;
    @Resource
    private FeeTypeService feeTypeService;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private StatementAccountDAO statementAccountDAO;

    @Override
    protected void prepareContext(StatementAccountJobContext context) {
        // 设置当前Job类型
        context.setJobType(JobType.CALCULATE_STATEMENT_ACCOUNT_JOB);
        // 设置当前Job使用的锁key
        context.setRedisLockKey(RedisLockKey.CALCULATE_STATEMENT_ACCOUNT_JOB);
        // 根据Job触发配置的频率，处理（默认：按月）
        FrequencyEnum frequencyEnum = context.getFrequency() == null ? FrequencyEnum.BY_MONTH : context.getFrequency();
        switch (frequencyEnum) {
            case BY_DAY:
                // 按天
                // 待结合需求实现....
                throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
            case BY_MONTH:
                // 按月
                context.setFrequency(frequencyEnum);
                // 周期：开始-上月1日，结束-上月最后一天
                Date cycleBeginTime = DateUtils.getUpMonthStart();
                Date cycleEndTime = DateUtils.getUpMonthEnd();
                context.setCycleBeginTime(cycleBeginTime);
                context.setCycleEndTime(cycleEndTime);
                // 对账单批次号：格式yyyyMM，上月
                String statementBatchNo = DateUtils.convert2Str(cycleBeginTime, DateUtils.YM);
                context.setStatementBatchNo(statementBatchNo);
                break;
            case MANUAL:
                // 手动无需走Job，故不支持
            default:
                // 不支持
                throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
        }
        // 查看是否是手动触发
        super.prepareField(context);
    }

    @Override
    protected boolean isExecute(StatementAccountJobContext context) {
        // 账单明细导入Job是否完成
        boolean isJobDone = this.isJobDone(context.getBatchNo(), JobType.FEE_CHECK_INFO_IMPORT_JOB.getCode());
        if (!isJobDone) {
            log.warn("FEE_CHECK_INFO_IMPORT_JOB not done,context:{}", context);
            return false;
        }
        return super.isExecuteSharding(context);
    }

    @Override
    protected void dealData(StatementAccountJobContext context) {
        // 获取频率
        FrequencyEnum frequencyEnum = context.getFrequency();
        if (frequencyEnum == null) {
            log.error("frequencyEnum is null,context:{}", context);
            return;
        }
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        String scene = context.getTemporaryField();
        //根据scene 获取费用类型
        List<String> feeCodes = checkInfoDAO.selectFeeCodeByBizScene(scene);
        if(CollectionUtils.isEmpty(feeCodes)){
            log.error("CalculateStatementAccountService: feeCodes is null,context:{}", context);
            return;
        }
        // 根据频率，分片获取费用类型
        List<String> feeCodeList = feeTypeInfoDAO.selectFeeCodeByFrequency(frequencyEnum.getCode(), shardingTotal, shardingItem, feeCodes);
        if (CollectionUtils.isEmpty(feeCodeList)) {
            log.warn("feeCode is empty,context:{}", context);
            return;
        }
        Date cycleBeginTime = context.getCycleBeginTime();
        Date cycleEndTime = context.getCycleEndTime();
        // 成功、失败记数字
        int successNum = 0, failedNum = 0, count;
        List<FeeCheckInfo> feeCheckInfoSimpleList;
        BigDecimal statementAmount;
        FeeStatementAccountInfo feeStatementAccountInfo;
        for (String feeCode : feeCodeList) {
            try {
                //为了支持初始化对账单可再更新，所以先查询已存在对账单，如果存在则更新，不存在则新增 根据feeCode和对账单周期，查询是否存在【仅查询必要字段信息】
                FeeStatementAccountInfo oldInfo = statementAccountDAO.selectAccountInfoByFeeCodeAndBatchNo(feeCode, context.getStatementBatchNo());
                if(oldInfo != null && !StatementAccountStatus.INIT.getCode().equals(oldInfo.getStatus())){
                    //说明老的对账单已经不是初始化状态，则这条数据不变
                    continue;
                }
                // 根据费用类型、对账单周期、账单状态，查询范围内的账单明细【仅查询必要字段信息】
                feeCheckInfoSimpleList = checkInfoDAO.selectSimpleFeeCheckInfo(feeCode, cycleBeginTime, cycleEndTime,
                        FeeCheckInfoStatus.WAIT_CHECK.getCode());
                if (CollectionUtils.isEmpty(feeCheckInfoSimpleList)) {
                    log.debug("fee check info is empty then skip feeCode,context:{},feeCode:{}", context, feeCode);
                    continue;
                }
                //再补充已入账状态的账单
                if(oldInfo != null){
                    // 计算对账单金额
                    statementAmount = statementAccountService.calculateStatementAmount(feeCheckInfoSimpleList);
                    List<FeeCheckInfo> checkInList = checkInfoDAO.selectSimpleFeeCheckInfo(feeCode, cycleBeginTime, cycleEndTime,
                            FeeCheckInfoStatus.CHECK_IN.getCode());
                    if(CollectionUtils.isNotEmpty(checkInList)){
                        log.info("feeCode:{} have checkInListSize:{}", feeCode, checkInList.size());
                        statementAmount = statementAmount.add(statementAccountService.calculateStatementAmount(checkInList));
                    }
                    //更新对账单
                    oldInfo.setStatementUpdatedTime(new Date());
                    oldInfo.setUpdatedAt(new Date());
                    oldInfo.setStatementAmount(BigDecimalUtil.format(statementAmount));
                    count = statementAccountService.updateStatementAccount(oldInfo, feeCheckInfoSimpleList);
                    // 累加成功数据
                    successNum += count;
                } else {
                    // 计算对账单金额
                    statementAmount = statementAccountService.calculateStatementAmount(feeCheckInfoSimpleList);
                    // 组装对账单
                    feeStatementAccountInfo = this.assembleStatementAccountInfo(context, feeCode, statementAmount);
                    // 生成对账单
                    count = statementAccountService.generateStatementAccount(feeStatementAccountInfo, feeCheckInfoSimpleList);
                    // 累加成功数据
                    successNum += count;
                }
            } catch (Exception e) {
                log.error("generateStatementAccount fail,feeCode:{}", feeCode, e);
                failedNum++;
            }
        }
        // 累计成功、失败数据
        context.setSuccessDataNum(context.getSuccessDataNum() + successNum);
        context.setFailedDataNum(context.getFailedDataNum() + failedNum);
    }

    @Override
    protected void postExecute(StatementAccountJobContext context) {
        String parentJobType = context.getTemporaryField() + Constants.AND + context.getJobType().getCode();
        super.postExecuteSharding(context, parentJobType);
    }

    /**
     * 组装对账单
     *
     * @param context     上下文
     * @param feeCode     费用类型Code
     * @param checkAmount 对账单金额
     * @return FeeStatementAccountInfo 对账单
     */
    private FeeStatementAccountInfo assembleStatementAccountInfo(StatementAccountJobContext context,
                                                                 String feeCode, BigDecimal checkAmount) {
        Date now = new Date();
        FeeStatementAccountInfo statementAccount = new FeeStatementAccountInfo();
        statementAccount.setStatementAmount(BigDecimalUtil.format(checkAmount));
        statementAccount.setStatementAccountCode(statementAccountService.getStatementAccountCode());
        statementAccount.setBatchNo(context.getStatementBatchNo());
        statementAccount.setFeeCode(feeCode);
        statementAccount.setCycleBeginTime(context.getCycleBeginTime());
        statementAccount.setCycleEndTime(context.getCycleEndTime());
        statementAccount.setStatementGenerateTime(now);
        statementAccount.setStatus(StatementAccountStatus.INIT.getCode());
        statementAccount.setStatementUpdatedTime(now);
        statementAccount.setCreatedBy(Constants.SYSTEM);
        statementAccount.setUpdatedBy(Constants.SYSTEM);

        //新字段关联业务事项根据feeCode换取
        FeeTypeInfo feeTypeInfo = feeTypeService.queryFeeTypeByFeeCode(feeCode);
        if(feeTypeInfo != null){
            statementAccount.setBusinessItem(feeTypeInfo.getBusinessItem());
        }

        return statementAccount;
    }

    @Override
    public void runSingleJob(StatementAccountJobContext context){
        // 准备Context数据
        log.debug("prepareContext start,context:{}", context);
        this.prepareContext(context);
        // job是否可以运行
        Map<String, String> executes = this.isExecutes(context);
        if(MapUtils.isEmpty(executes)){
            return;
        }
        executes.forEach((k, v) -> {
            StatementAccountJobContext statementAccountJobContext = JsonUtil.convertValue(context, StatementAccountJobContext.class);
            statementAccountJobContext.setBatchNo(v);
            statementAccountJobContext.setTemporaryField(k);
            try {
                // 执行Job
                this.dealData(statementAccountJobContext);
            } catch (Exception e) {
                log.error("error,context:{}", statementAccountJobContext, e);
            }
            log.debug("dealData end,context:{}", statementAccountJobContext);
            // Job后置
            this.postExecute(statementAccountJobContext);
            log.debug("postExecute end,context:{}", statementAccountJobContext);
        });
    }

    private Map<String, String> isExecutes(StatementAccountJobContext context) {
        String key = context.getRedisLockKey().getCode();
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,context:{}", context);
            return null;
        }
        try {
            Map<String, String> importJobMap = new HashMap<>();
            Map<String, String> res = new HashMap<>();
            // manual
            if (context.getIsExecuteByManual()) {
                //判断context中的scene是否为空，如果不为空说明指定了具体业务场景
                String scene = context.getTemporaryField();
                if(Constants.ALL.equals(scene)){
                    String importJobType = Constants.LIKE + Constants.AND + JobType.FEE_CHECK_INFO_MIDDLE_JOB.getCode();
                    checkSceneIsExecutes(importJobType, importJobMap);
                } else {
                    //对账单Job要依赖于账单补偿Job 因为指定了scene所以可以确定job的唯一性，所以直接取第一条
                    String importJobType = scene + Constants.AND + JobType.FEE_CHECK_INFO_MIDDLE_JOB.getCode();
                    List<BatchJobStatus> batchJobStatuses = super.selectListBatchNoByToday(importJobType, DateUtils.currentDay());
                    if(CollectionUtils.isEmpty(batchJobStatuses) || !JobStatus.DONE.getCode().equals(batchJobStatuses.get(0).getStatus())){
                        //说明依赖job没有或者是没有执行完成，跳过
                        log.info("importJobType is not done,importJobType:{}", importJobType);
                        return importJobMap;
                    }
                    importJobMap.put(scene, batchJobStatuses.get(0).getBatchNo());
                }
            } else {
                // auto 就遍历所有业务场景
                String importJobType = Constants.LIKE + Constants.AND + JobType.FEE_CHECK_INFO_MIDDLE_JOB.getCode();
                checkSceneIsExecutes(importJobType, importJobMap);
            }
            //获取到了所有状态为DONE的importJob的batchNo
            importJobMap.forEach((k, v) -> {
                String parentJobType = k + Constants.AND + context.getJobType().getCode();
                if(super.isExecuteSharding(context, parentJobType, v)){
                    res.put(k, v);
                }
            });
            return res;
        } catch (Exception e) {
            log.error("error,context:{}", context, e);
            return null;
        } finally {
            distributedLock.unlock(key);
        }
    }

    private void checkSceneIsExecutes(String jobType, Map<String, String> res) {
        // 没有指定业务场景,就遍历所有业务场景 模糊查询
        List<BatchJobStatus> batchJobStatuses = super.selectListBatchNoByToday(jobType, DateUtils.currentDay());
        //获取所有业务场景的第一条jobStatus
        if(CollectionUtils.isEmpty(batchJobStatuses)){
            log.info("importJobType is not done,importJobType:{}", jobType);
            return;
        }
        batchJobStatuses.forEach(batchJobStatus -> {
            if(JobStatus.DONE.getCode().equals(batchJobStatus.getStatus())){
                String[] split = batchJobStatus.getJobType().split(Constants.AND);
                if(!ArrayUtils.isEmpty(split)){
                    res.put(split[0], batchJobStatus.getBatchNo());
                }
            }
            log.info("feeCheckInfoMiddleService:importJobType have data,importJobStatus:{}", JSONObject.toJSONString(batchJobStatus));
        });
    }

}
