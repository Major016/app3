package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcLoanInfo;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.converter.OrderInfoConverter;
import cn.caijiajia.aresjob.datahub.dao.AdsAppCollectPushOrderInfoDfDAO;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushOrderInfoDf;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushOrderInfoDfExample;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.aresjob.constant.RedisConstant.REDIS_ORDER_INFO_COUNT;

/**
 * 订单信息导入
 */
@Service
@Slf4j
public class OrderInfoImportService extends CollectionAbstractService<CollectionContext, Integer> {

    @Resource(name = "aresjob")
    private RedisClient redisClient;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private Configs configs;
    @Autowired
    private PlcLoanInfoService loanInfoService;
    @Autowired
    private PlcBatchJobService plcBatchJobService;
    @Autowired
    private PlcDayJobLogService dayJobLogService;
    @Autowired
    private AdsAppCollectPushOrderInfoDfDAO adsAppCollectPushOrderInfoDfDAO;
    @Autowired
    private OrderInfoConverter orderInfoConverter;

    /**
     * 是否执行
     * @param context 上下文
     * @return 是否执行
     */
    @Override
    public boolean isExecute(CollectionContext context) {
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        String lock = RedisConstant.REDIS_KEY_PREFIX + jobType + "_" + batchNo + "_" + context.getTenantCode();
        try {
            distributedLock.lock(lock);

            List<String> dependenceCollectionJobs = context.getDependenceCollectionJobs();
            if(!CollectionUtils.isEmpty(dependenceCollectionJobs)){
                List<PlcBatchJobStatus> statusByList = plcBatchJobService.findStatusByList(batchNo, dependenceCollectionJobs);
                if(CollectionUtils.isEmpty(statusByList)){
                    log.info("OrderInfoImportService前置job未完成：" + JSON.toJSONString(dependenceCollectionJobs));
                    return false;
                }
                Map<String, String> map = statusByList.stream().collect(Collectors.toMap(PlcBatchJobStatus::getJobType, PlcBatchJobStatus::getStatus, (key1, key2) -> key2));
                for (String dependenceCollectionJob: dependenceCollectionJobs) {
                    if(!CollectionJobStatusEnum.DONE.name().equals(map.get(dependenceCollectionJob))){
                        log.info("OrderInfoImportService前置job未完成：" + dependenceCollectionJob);
                        return false;
                    }
                }
            }

            Integer shardingItem = context.getShardingItem();
            PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobService.selectChildByBatchNoAndJobTypeAndItem(batchNo, jobType, shardingItem);
            if(Objects.nonNull(plcBatchJobStatusChild)){
                log.info("订单导入子任务已存在");
                return false;
            }
            //看主任务是否完成
            String status = plcBatchJobService.findStatus(batchNo, jobType);
            if(StringUtils.isNotEmpty(status) && CollectionJobStatusEnum.DONE.name().equals(status)){
                log.info("订单导入已完成");
                return false;
            }

            //初始化父job
            if (StringUtils.isBlank(status)) {
                initParentJob(context.getBatchNo(), jobType,context.getTenantCode());
            }
            //初始化子job
            initChildJob(context.getBatchNo(), jobType,context.getShardingItem(),context.getTenantCode());
            log.info("订单导入当前节点：{}",shardingItem);
            return true;
        }catch (Exception e){
            log.info("订单导入job异常", e);
            return false;
        }finally {
            distributedLock.unlock(lock);
        }
    }

    /**
     * 获取batchNo
     * @param context 上下文
     * @return batchNo
     */
    @Override
    public String getBatchNo(CollectionContext context) {
        return BatchNoUtil.getSimpleBatchNo();
    }

    /**
     * 获取数据
     * @param batchNo batchNo
     * @param context 上下文
     * @return 数据
     */
    @Override
    public List<Integer> getData(String batchNo, CollectionContext context) {
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        return adsAppCollectPushOrderInfoDfDAO.selectByBatchNoAndSharding(batchNo, shardingTotal, shardingItem);
    }

    /**
     * 处理数据
     * @param context 上下文
     * @param ids       ids
     */
    @Override
    public void dealData(CollectionContext context, List<Integer> ids) {
        if(IterableUtils.isEmpty(ids)){
            return;
        }
        String batchNo = context.getBatchNo();
        try {
            AdsAppCollectPushOrderInfoDfExample example = new AdsAppCollectPushOrderInfoDfExample();
            example.createCriteria().andEtlIdIn(ids);
            List<AdsAppCollectPushOrderInfoDf> orderInfoDfs = adsAppCollectPushOrderInfoDfDAO.selectByExample(example);
            // 转map
            Map<String, AdsAppCollectPushOrderInfoDf> mtCaseInfoHashMap = orderInfoDfs.stream()
                    .collect(Collectors.toMap(AdsAppCollectPushOrderInfoDf::getOrderNo, mtOrderInfo -> mtOrderInfo, (k1, k2) -> k2));
            // 分组
            Integer aresSqlBatchSize = configs.getAresSqlBatchSize();
            Iterables.partition(mtCaseInfoHashMap.keySet(), aresSqlBatchSize)
                    // 遍历
                    .forEach(orderList -> {
                        // 处理数据
                        this.executeData(orderList, mtCaseInfoHashMap, batchNo);
                    });
        } finally {
            context.getCompleteCount().addAndGet(ids.size());
            redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT+batchNo, ids.size());
        }
    }

    /**
     * 执行数据
     * @param context 上下文对象
     */
    @Override
    public void postExecute(CollectionContext context) {
        //执行规则码变化操作
        String batchNo = context.getBatchNo();
        String jobType = context.getCollectionJobEnum().name();
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        long completeCount = context.getCompleteCount().longValue();
        //更新子job
        updateChildJobStatus(batchNo, jobType, shardingItem,
                context.getTenantCode(), CollectionJobStatusEnum.DONE.name(), completeCount);
        String lock = RedisConstant.REDIS_KEY_PREFIX + jobType + "_" + batchNo + "_" + context.getTenantCode();
        try {
            distributedLock.lock(lock);
            String parentStatus = plcBatchJobService.getStatusByBatchNoJobTenant(batchNo,
                    jobType,context.getTenantCode());
            if (StringUtils.equals(parentStatus, CollectionJobStatusEnum.DONE.name())) {
                return;
            }
            //父job未完成
            int childDoneCount = plcBatchJobService.getDoneStatusNumByBatchNoJobTenant(batchNo,
                    jobType,context.getTenantCode());
            if (shardingTotal == childDoneCount) {
                Long caseOrderInfoIds = adsAppCollectPushOrderInfoDfDAO.countByBatchNo(batchNo);
                Long caseOrderInfoCount = redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT+batchNo, 0);
                redisClient.getRedisOps().expire(REDIS_ORDER_INFO_COUNT+batchNo,2, TimeUnit.HOURS);
                int doneStatusByType = plcBatchJobService.countByStatusAndBatchNoAndJobType(batchNo, jobType, Tenant.SHUHE.getCode());
                if (caseOrderInfoIds.equals(caseOrderInfoCount)||shardingTotal==doneStatusByType){
                    plcBatchJobService.updateStatusByBatchNoJobTenant(batchNo, jobType, Tenant.SHUHE.getCode(), CollectionJobStatusEnum.DONE.name(), caseOrderInfoCount);
                    saveJobLog(caseOrderInfoIds, batchNo, jobType);
                    redisClient.delete(REDIS_ORDER_INFO_COUNT + batchNo);
                    redisClient.delete(REDIS_ORDER_INFO_COUNT + "errCount" + batchNo);
                    redisClient.delete(REDIS_ORDER_INFO_COUNT + "updateCount" + batchNo);
                }
            }
        } finally {
            distributedLock.unlock(lock);
        }
    }

    /**
     * 数据拆分数量
     * @return int
     */
    @Override
    public int dataSplitQuantity() {
        return configs.getDayClearBatchMaxCount();
    }

    /**
     * 处理数据
     * @param loanNoList         loanNoList
     * @param mtCaseInfoHashMap  mtCaseInfoHashMap
     * @param batchNo            batchNo
     */
    private void executeData(List<String> loanNoList, Map<String, AdsAppCollectPushOrderInfoDf> mtCaseInfoHashMap, String batchNo) {
        int size = loanNoList.size();
        // 需要插入的数据
        List<PlcLoanInfo> caseInfosInserts = new ArrayList<>(size);
        // 需要更新的数据
        List<PlcLoanInfo> caseInfosUpdates = new ArrayList<>(size);
        // 处理
        this.copyData(loanNoList, mtCaseInfoHashMap, caseInfosUpdates, caseInfosInserts);
        // 更新
        this.updateOrInsert(caseInfosInserts, caseInfosUpdates, batchNo);
    }

    /**
     * 复制数据
     *
     * @param loanNoList        订单数据
     * @param mtCaseInfoHashMap map
     * @param caseInfosUpdates  更新
     * @param caseInfosInserts  新增
     */
    private void copyData(List<String> loanNoList, Map<String, AdsAppCollectPushOrderInfoDf> mtCaseInfoHashMap,
                          List<PlcLoanInfo> caseInfosUpdates, List<PlcLoanInfo> caseInfosInserts) {
        // 当前小批次数据
        List<String> cpOrderList = new ArrayList<>(loanNoList);
        // 查询需要的字段
        List<PlcLoanInfo> loanDbList = loanInfoService.findLoanNoByLoanNo(loanNoList);
        if (!CollectionUtils.isEmpty(loanDbList)) {
            // 更新
            loanDbList.forEach(loan -> {
                // 组装更新数据
                Long id = loan.getId();
                String loanNo = loan.getLoanNo();
                AdsAppCollectPushOrderInfoDf mtOrderInfo = mtCaseInfoHashMap.get(loanNo);
                if (mtOrderInfo != null) {
                    PlcLoanInfo loanInfo = orderInfoConverter.toPlcLoanInfo(mtOrderInfo);
                    loanInfo.setId(id);
                    caseInfosUpdates.add(loanInfo);
                }
                // 移除当前小批数据里面的订单
                cpOrderList.remove(loanNo);
            });
        }
        // 新增
        cpOrderList.forEach(orderNo -> {
            AdsAppCollectPushOrderInfoDf mtOrderInfo = mtCaseInfoHashMap.get(orderNo);
            if (mtOrderInfo != null) {
                caseInfosInserts.add(orderInfoConverter.toPlcLoanInfo(mtOrderInfo));
            }
        });
    }

    /**
     * saveJobLog
     * @param caseResultInfoIds caseResultInfoIds
     * @param batchNo batchNo
     * @param jobName jobName
     */
    public void saveJobLog(Long caseResultInfoIds, String batchNo, String jobName){
        Date begin = plcBatchJobService.findBeginDateByType(batchNo, jobName);
        if(begin==null){
            log.info("未查到类型：{},批次号：{}的开始时间", jobName, batchNo);
            return;
        }
        Long caseResultInfoErrorCount = redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT+"errCount"+batchNo, 0);
        if (Objects.isNull(caseResultInfoErrorCount)){
            caseResultInfoErrorCount = 0L;
        }
        Long increment = redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT + "updateCount" + batchNo, 0);
        if (Objects.isNull(increment)){
            increment = 0L;
        }
        String log ="新增成功订单数量："+(caseResultInfoIds-caseResultInfoErrorCount-increment)+",更新成功订单数量："+increment+",失败数量："+caseResultInfoErrorCount;
        dayJobLogService.insertPlcDayJobLog(begin, batchNo, jobName, log);
    }
    /**
     * 更新或新增
     * @param loanInfosInserts loanInfosInserts
     * @param loanInfosupdates loanInfosupdates
     * @param batchNo batchNo
     */
    private void updateOrInsert(List<PlcLoanInfo> loanInfosInserts , List<PlcLoanInfo> loanInfosupdates, String batchNo){
        if(!CollectionUtils.isEmpty(loanInfosInserts)){
            this.batchInsertLoanInfo(loanInfosInserts, batchNo);
        }
        if(!CollectionUtils.isEmpty(loanInfosupdates)){
            this.batchUpdateLoanInfo(loanInfosupdates, batchNo);
            redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT+"updateCount"+batchNo, loanInfosupdates.size());
        }
    }

    /**
     * 转换
     * @param source source
     * @param target target
     */
    private void  convertBenaToBena(AdsAppCollectPushOrderInfoDf source, PlcLoanInfo target){
        target.setLoanNo(source.getOrderNo());
        target.setCaseNumber(source.getCustomerNo());
        target.setAccountNo(source.getAccountNo());
        target.setAccountLimit(source.getAccountLimit()==null?source.getAccountLimit():source.getAccountLimit().movePointLeft(2));
        target.setOrderStatus(source.getOrderStatus());
        target.setOverdueStatus(source.getOverdueStatus());
        target.setOverdueDays(source.getOverdueDays());
        target.setCrtTime(source.getCrtTime());
        target.setDueDate(source.getDueDate());
        target.setAccountType(source.getAccountType());
        target.setOrderType(source.getOrderType());
        target.setLastRepaymentTime(source.getLastRepaymentTime());
        target.setFundChannel(source.getFundChannel());
        target.setLoanCardBank(source.getLoanCardBank());
        target.setLoanCardNo(source.getLoanCardNo());
        target.setOrderAmount(source.getOrderPrinciple());
        target.setIsSpecialFund(source.getIsSpecialFund());
        target.setTotalStage(source.getTotalStage());
        target.setMinOverdueStage(source.getMinOverdueStage());
        target.setBatchNo(source.getBatchNo());
        target.setCaseNumber(source.getCustomerNo());
        target.setOrderPrinciple(source.getOrderPrinciple()==null?source.getOrderPrinciple():source.getOrderPrinciple().movePointLeft(2));
        target.setCollectionStatus("入催");
        target.setApiUid(source.getApiUid());
        target.setOrderChannel(source.getOrderChannel());
        target.setDataTag(source.getDataTag());
        target.setTenantCode(Tenant.SHUHE.getCode());
    }

    /**
     * 批量插入
     * @param loanInfos loanInfos
     * @param batchNo batchNo
     */
    public void batchInsertLoanInfo(List<PlcLoanInfo> loanInfos, String batchNo){
        if (loanInfos.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        List<List<PlcLoanInfo>> partition = Lists.partition(loanInfos, batchSize);
        for (List<PlcLoanInfo> subPlcLoanInfos : partition) {
            try {
                loanInfoService.plcBatchInsert(subPlcLoanInfos);
            }catch (Exception e){
                for (PlcLoanInfo plcLoanInfo : subPlcLoanInfos) {
                    String caseNumber = plcLoanInfo.getCaseNumber();
                    try {
                        loanInfoService.insertOne(plcLoanInfo);
                    } catch (Exception ex) {
                        redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT + "errCount" + batchNo, 1);
                        log.error("loanInfoInsert,id:{},error信息{}:",caseNumber, ex.getMessage());
                    }
                }
            }
        }
    }

    /**
     * 批量更新
     * @param loanInfos loanInfos
     * @param batchNo batchNo
     */
    public void batchUpdateLoanInfo(List<PlcLoanInfo> loanInfos, String batchNo){
        if (loanInfos.size() <= 0){
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;

        List<List<PlcLoanInfo>> partition = Lists.partition(loanInfos, batchSize);
        partition.forEach(subPlcLoanInfos -> {
            try {
                loanInfoService.plcBatchUpdate(subPlcLoanInfos);
            }catch (Exception e){
                for (PlcLoanInfo plcLoanInfo : subPlcLoanInfos) {
                    String caseNumber = plcLoanInfo.getCaseNumber();
                    try {
                        loanInfoService.updateOne(plcLoanInfo);
                    } catch (Exception ex) {
                        redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT + "errCount" + batchNo, 1);
                        log.error("loanInfoUpdate,id:{},error信息{}:",caseNumber, ex.getMessage());
                    }
                }
            }
        });
        do {
            if(loanInfos.size() - start < size){
                //不足500数量，重新计算size
                size = loanInfos.size()-start;
            }
            List<PlcLoanInfo> subPlcLoanInfos = loanInfos.subList(start, start + size);
            try {
                loanInfoService.plcBatchUpdate(subPlcLoanInfos);
            }catch (Exception e){
                for (PlcLoanInfo plcLoanInfo : subPlcLoanInfos) {
                    String caseNumber = plcLoanInfo.getCaseNumber();
                    try {
                        loanInfoService.updateOne(plcLoanInfo);
                    } catch (Exception ex) {
                        redisClient.getRedisOps().opsForValue().increment(REDIS_ORDER_INFO_COUNT + "errCount" + batchNo, 1);
                        log.error("loanInfoUpdate,id:{},error信息{}:",caseNumber, ex.getMessage());
                    }
                }
            }
            start += size;
        } while (start < loanInfos.size());
    }

}
