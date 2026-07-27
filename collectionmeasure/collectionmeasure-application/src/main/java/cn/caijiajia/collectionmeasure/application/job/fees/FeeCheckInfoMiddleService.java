package cn.caijiajia.collectionmeasure.application.job.fees;

import cn.caijiajia.collectionmeasure.application.job.AbstractJobHandler;
import cn.caijiajia.collectionmeasure.application.job.context.impl.CountNumContext;
import cn.caijiajia.collectionmeasure.application.service.fees.CheckInfoService;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.JsonUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.FeeCheckInfoMiddleStatus;
import cn.caijiajia.collectionmeasure.domain.enums.JobStatus;
import cn.caijiajia.collectionmeasure.domain.enums.JobType;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.domain.fee.FeeAmountBO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeCheckInfoMiddleDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 账单补偿Job
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class FeeCheckInfoMiddleService extends AbstractJobHandler<CountNumContext> {
    @Resource
    private FeeCheckInfoMiddleDAO checkInfoMiddleDAO;
    @Resource
    private FeeCheckInfoCommonService commonService;
    @Resource
    private CheckInfoService checkInfoService;
    @Resource
    private DistributedLock distributedLock;

    @Override
    protected void prepareContext(CountNumContext context) {
        context.setJobType(JobType.FEE_CHECK_INFO_MIDDLE_JOB);
        context.setRedisLockKey(RedisLockKey.FEE_CHECK_INFO_MIDDLE_JOB);
        // 成功、失败记数字
        context.setSuccessAtomicNum(new AtomicInteger());
        context.setFailedAtomicNum(new AtomicInteger());
        super.prepareField(context);
    }

    @Override
    protected boolean isExecute(CountNumContext context) {
        return super.isExecuteSharding(context);
    }

    @Override
    protected void dealData(CountNumContext context) {
        // 分片获取数据 再加上bizScene条件
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        String bizScene = context.getTemporaryField();
        //获取当前时间之前3月的时间
        Date date = DateUtils.subtractDays(new Date(), 90);
        List<Long> currentIdList = checkInfoMiddleDAO.selectIdByStatus(FeeCheckInfoMiddleStatus.WAIT_GENERATE.getCode(), shardingTotal, shardingItem, bizScene, date);
        log.info("bizScene :{}, currentIdList size:{}", bizScene, currentIdList.size());
        if (CollectionUtils.isEmpty(currentIdList)) {
            log.debug("empty data,context:{}", context);
            return;
        }
        // 分组
        List<List<Long>> list = Lists.partition(currentIdList, super.configs.getFeeCheckInfoMiddleCount());
        // 并行处理
        list.parallelStream().forEach(itemList -> this.executeId(context, itemList));
        // 累计成功、失败数据
        context.setSuccessDataNum(context.getSuccessDataNum() + context.getSuccessAtomicNum().get());
        context.setFailedDataNum(context.getFailedDataNum() + context.getFailedAtomicNum().get());
    }

    @Override
    protected void postExecute(CountNumContext context) {
        String parentJobType = context.getTemporaryField() + Constants.AND + context.getJobType().getCode();
        super.postExecuteSharding(context, parentJobType);
    }

    /**
     * 补偿账单数据
     *
     * @param context 上下文
     * @param idList  小批次Id
     */
    private void  executeId(CountNumContext context, List<Long> idList) {
        // 小批量查询DB
        List<FeeCheckInfoMiddle> feeCheckInfoMiddleList = this.queryFeeCheckInfoMiddleList(idList);
        if (CollectionUtils.isEmpty(feeCheckInfoMiddleList)) {
            log.debug("feeCheckInfoMiddleList is empty,context:{}", context);
            // 失败记数字
            context.addFailedNum(idList.size());
            return;
        }
        this.executeData(context, feeCheckInfoMiddleList);
    }

    /**
     * 执行数据
     *
     * @param context                上下文
     * @param feeCheckInfoMiddleList 小批次数据
     */
    private void executeData(CountNumContext context, List<FeeCheckInfoMiddle> feeCheckInfoMiddleList) {
        // by supplierName 分组
        Map<String, Map<String, List<FeeCheckInfoMiddle>>> groupBySupplierAndFeeTypeMap = feeCheckInfoMiddleList.stream()
                .collect(Collectors.groupingBy(FeeCheckInfoMiddle::getSupplierName, Collectors.groupingBy(FeeCheckInfoMiddle::getFeeTypeName)));
        // 遍历处理
        groupBySupplierAndFeeTypeMap.forEach((supplierName, groupFeeTypeMap) -> {
            // by feeTypeName 分组
            groupFeeTypeMap.forEach((feeTypeName, itemList) -> {
                // 补偿费用类型
                FeeTypeInfo feeTypeInfo = commonService.queryFeeTypeInfoBySupplierAndFeeNameCache(supplierName, feeTypeName);
                // 费用类型是否存在或者是费用类型存在但是没有该类型的单价列表
                if (feeTypeInfo == null) {
                    // 匹配不到费用类型，跳过处理
                    log.debug("get FeeCode fail,supplierName:{},feeTypeName:{},size:{}", supplierName, feeTypeName, itemList.size());
                    context.addFailedNum(itemList.size());
                    return;
                }
                int size = itemList.size();
                List<FeeCheckInfoMiddle> feeCheckInfoMiddleUpdateList = new ArrayList<>(size);
                List<FeeCheckInfo> feeCheckInfoInsertList = new ArrayList<>(size);
                // 遍历处理
                for (FeeCheckInfoMiddle feeCheckInfoMiddle : itemList) {
                    try {
                        // 生成账单
                        String batchNo = context.getBatchNo();
                        Long id = feeCheckInfoMiddle.getId();
                        // 更新补充记录对象
                        FeeCheckInfoMiddle updateFeeCheckInfoMiddle = new FeeCheckInfoMiddle();
                        updateFeeCheckInfoMiddle.setId(id);
                        // 获取费用Code
                        String feeCode = feeCheckInfoMiddle.getFeeCode();
                        if (StringUtils.isBlank(feeCode)) {
                            feeCode = feeTypeInfo.getFeeCode();
                            // 更新中间表费用类型Code
                            feeCheckInfoMiddle.setFeeCode(feeCode);
                            updateFeeCheckInfoMiddle.setFeeCode(feeCode);
                        }
                        // 更新中间表状态
                        updateFeeCheckInfoMiddle.setStatus(FeeCheckInfoMiddleStatus.GENERATED.getCode());
                        // 计算价格
                        FeeAmountBO feeAmountBO = checkInfoService.calculatePrice(feeTypeInfo, feeCheckInfoMiddle);
                        if (feeAmountBO == null) {
                            log.debug("checkAmount is null,id:{},feeCode:{}", id, feeTypeInfo.getFeeCode());
                            // 累加失败数据
                            context.incrementFailed();
                            continue;
                        }
                        // 生成账单
                        FeeCheckInfo feeCheckInfo = checkInfoService.buildCheckInfo(feeCheckInfoMiddle, feeAmountBO, batchNo);
                        // 添加到待新增List
                        feeCheckInfoInsertList.add(feeCheckInfo);
                        // 账单生成成功，添加中间到待更新List
                        feeCheckInfoMiddleUpdateList.add(updateFeeCheckInfoMiddle);
                        // 累加成功数据
                        context.incrementSuccess();
                    } catch (Exception e) {
                        log.error("compensate,error,id:{}", feeCheckInfoMiddle.getId(), e);
                        // 累加失败数据
                        context.incrementFailed();
                    }
                }
                if (CollectionUtils.isEmpty(feeCheckInfoMiddleUpdateList)) {
                    log.debug("feeCheckInfoMiddleUpdateList is empty,batchNo:{}", context.getBatchNo());
                    return;
                }
                // 批量保存
                checkInfoService.batchSaveCheckInfo(feeCheckInfoMiddleUpdateList, feeCheckInfoInsertList);
            });
        });
    }

    /**
     * 查询中间表数据
     *
     * @param idList id
     * @return List<FeeCheckInfoMiddle>
     */
    private List<FeeCheckInfoMiddle> queryFeeCheckInfoMiddleList(List<Long> idList) {
        FeeCheckInfoMiddleExample feeCheckInfoMiddleExample = new FeeCheckInfoMiddleExample();
        feeCheckInfoMiddleExample.createCriteria().andIdIn(idList);
        return checkInfoMiddleDAO.selectByExample(feeCheckInfoMiddleExample);
    }

    @Override
    public void runSingleJob(CountNumContext context){
        // 准备Context数据
        log.debug("prepareContext start,context:{}", context);
        this.prepareContext(context);
        // job是否可以运行
        Map<String, String> executes = this.isExecutes(context);
        if(MapUtils.isEmpty(executes)){
            return;
        }
        executes.forEach((k, v) -> {
            CountNumContext countNumContext = JsonUtil.convertValue(context, CountNumContext.class);
            countNumContext.setBatchNo(v);
            countNumContext.setTemporaryField(k);
            try {
                // 执行Job
                this.dealData(countNumContext);
            } catch (Exception e) {
                log.error("error,context:{}", countNumContext, e);
            }
            log.debug("dealData end,context:{}", countNumContext);
            // Job后置
            this.postExecute(countNumContext);
            log.debug("postExecute end,context:{}", countNumContext);
        });
    }

    /**
     * 查看job是否可以执行，存在多个可执行情况
     * @param context context
     * @return Map<String, String> key: jobType, value: batchNo
     */
    protected Map<String, String> isExecutes(CountNumContext context){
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
                    String importJobType = Constants.LIKE + Constants.AND + JobType.FEE_CHECK_INFO_IMPORT_JOB.getCode();
                    checkSceneIsExecutes(importJobType, importJobMap);
                } else {
                    //补偿Job要依赖于账单导入Job 因为指定了scene所以可以确定job的唯一性，所以直接取第一条
                    String importJobType =scene + Constants.AND + JobType.FEE_CHECK_INFO_IMPORT_JOB.getCode();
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
                String importJobType = Constants.LIKE + Constants.AND + JobType.FEE_CHECK_INFO_IMPORT_JOB.getCode();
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
